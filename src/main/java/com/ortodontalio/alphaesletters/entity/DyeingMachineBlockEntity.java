package com.ortodontalio.alphaesletters.entity;

import com.ortodontalio.alphaesletters.AlphaesLetters;
import com.ortodontalio.alphaesletters.handlers.BlockPositionPayload;
import com.ortodontalio.alphaesletters.handlers.DyeingMachineScreenHandler;
import com.ortodontalio.alphaesletters.inventory.ImplementedInventory;
import com.ortodontalio.alphaesletters.recipe.DyeingMachineRecipe;
import com.ortodontalio.alphaesletters.tech.DyeingMachine;
import com.ortodontalio.alphaesletters.util.AlphaesUtils;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

import static com.ortodontalio.alphaesletters.tech.DyeingMachine.LIT;
import static com.ortodontalio.alphaesletters.tech.DyeingMachine.WATERED;

public class DyeingMachineBlockEntity extends BlockEntity implements ExtendedMenuProvider<BlockPositionPayload>, ImplementedInventory {
    private static final String PROGRESS_KEY = String.format("%s.progress", DyeingMachine.ID);
    private static final String FUEL_TIME_KEY = String.format("%s.fuelTime", DyeingMachine.ID);
    private static final String MAX_FUEL_TIME_KEY = String.format("%s.maxFuelTime", DyeingMachine.ID);
    private final SimpleContainer inventory = new SimpleContainer(4);
    public static final int NO_WATERED = 0;
    public static final int HALF_DOWN_WATERED = 1;
    public static final int HALF_WATERED = 2;
    public static final int HALF_UP_WATERED = 3;
    public static final int FULL_WATERED = 4;
    public static final int WATER_BUCKET_FUEL_STRENGTH = 5000;
    private final RecipeManager.CachedCheck<DyeingMachineRecipeInput, DyeingMachineRecipe> matchGetter;
    protected final SimpleContainerData propertyDelegate;
    private int progress = 0;
    private final int maxProgress = 360;
    private int fuelTime = 0;
    private int maxFuelTime = 0;

    public DyeingMachineBlockEntity(BlockPos pos, BlockState state) {
        super(AlphaesBlockEntities.dyeingMachineEntity, pos, state);
        this.matchGetter = RecipeManager.createCheck(DyeingMachineRecipe.Type.INSTANCE);
        propertyDelegate = new SimpleContainerData(4);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return inventory.getItems();
    }

    @Override
    public @NonNull Component getDisplayName() {
        return Component.translatable(String.format("block.%s.%s", AlphaesLetters.MOD_ID, DyeingMachine.ID));
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, @NonNull Inventory inv, @NonNull Player player) {
        return new DyeingMachineScreenHandler(syncId, inv, this, propertyDelegate);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, getItems());
        output.putInt(PROGRESS_KEY, progress);
        output.putInt(FUEL_TIME_KEY, fuelTime);
        output.putInt(MAX_FUEL_TIME_KEY, maxFuelTime);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, getItems());
        progress = input.getIntOr(PROGRESS_KEY, 0);
        fuelTime = input.getIntOr(FUEL_TIME_KEY, 0);
        maxFuelTime = input.getIntOr(MAX_FUEL_TIME_KEY, 0);
    }

    public void fillWater(Level world, BlockPos pos) {
        fuelTime = WATER_BUCKET_FUEL_STRENGTH;
        maxFuelTime = fuelTime;
        setWateredState(world, FULL_WATERED);
        world.playSound(null, pos, SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.BLOCKS, 0.2F, 0.2F);
    }

    public void emptyWater(Level world, BlockPos pos) {
        fuelTime = 0;
        maxFuelTime = fuelTime;
        setLitState(world, false);
        setWateredState(world, NO_WATERED);
        world.playSound(null, pos, SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.BLOCKS, 0.15F, 0.001F);
    }

    private static boolean isFuelLessHalf(DyeingMachineBlockEntity entity) {
        return entity.fuelTime < entity.maxFuelTime / 2;
    }

    private static boolean isFuelLessHalfUp(DyeingMachineBlockEntity entity) {
        return entity.fuelTime < entity.maxFuelTime / 1.4;
    }

    private static boolean isFuelLessHalfDown(DyeingMachineBlockEntity entity) {
        return entity.fuelTime < entity.maxFuelTime / 3.4;
    }

    private void setLitState(Level world, boolean value) {
        world.setBlock(getBlockPos(), getBlockState().setValue(LIT, value), 3);
    }

    private void setWateredState(Level world, int value) {
        world.setBlock(getBlockPos(), getBlockState().setValue(WATERED, value), 3);
    }

    public static void tick(Level world, BlockPos pos, BlockState state, DyeingMachineBlockEntity entity) {
        entity.propertyDelegate.set(0, entity.progress);
        entity.propertyDelegate.set(1, entity.maxProgress);
        entity.propertyDelegate.set(2, entity.fuelTime);
        entity.propertyDelegate.set(3, entity.maxFuelTime);
        if (!world.hasNeighborSignal(pos)) {
            if (!hasPowderInResSlot(entity)) {
                entity.resetProgress();
            }
            if (hasFuelInFuelSlot(entity)) {
                entity.fillWater(world, pos);
                entity.setItem(0, Items.BUCKET.getDefaultInstance());
            }
            if (hasRecipe(world, entity)) {
                workProcess(world, state, entity);
                entity.setChanged();
            } else if (world instanceof ServerLevel) {
                entity.setLitState(world, false);
            }
        } else {
            entity.setLitState(world, false);
        }
    }

    private static void workProcess(Level world, BlockState state, DyeingMachineBlockEntity entity) {
        if (isConsumingFuel(entity)) {
            entity.setLitState(world, true);
            entity.progress++;
            entity.fuelTime--;
            if (isFuelLessHalfUp(entity) && state.getValue(WATERED) == FULL_WATERED) {
                entity.setWateredState(world, HALF_UP_WATERED);
            }
            if (isFuelLessHalf(entity) && state.getValue(WATERED) == HALF_UP_WATERED) {
                entity.setWateredState(world, HALF_WATERED);
            }
            if (isFuelLessHalfDown(entity) && state.getValue(WATERED) == HALF_WATERED) {
                entity.setWateredState(world, HALF_DOWN_WATERED);
            }
            if (entity.progress > entity.maxProgress) {
                craftItem(world, entity);
                entity.setLitState(world, true);
            }
        } else {
            if (state.getValue(WATERED) != NO_WATERED) {
                entity.setLitState(world, false);
                entity.setWateredState(world, NO_WATERED);
            }
        }
    }

    private static boolean hasFuelInFuelSlot(DyeingMachineBlockEntity entity) {
        return !entity.getItem(0).isEmpty() && entity.getItem(0).is(Items.WATER_BUCKET);
    }

    private static boolean hasPowderInResSlot(DyeingMachineBlockEntity entity) {
        return !entity.getItem(1).isEmpty();
    }

    private static boolean isConsumingFuel(DyeingMachineBlockEntity entity) {
        return entity.fuelTime > 0;
    }

    public static boolean isFullyWatered(DyeingMachineBlockEntity entity) {
        return isConsumingFuel(entity) && entity.fuelTime == entity.maxFuelTime;
    }

    private static boolean hasRecipe(Level world, DyeingMachineBlockEntity entity) {
        SimpleContainer inventory = new SimpleContainer(entity.inventory.getContainerSize());
        for (int i = 0; i < entity.inventory.getContainerSize(); i++) {
            inventory.setItem(i, entity.getItem(i));
        }

        if (world instanceof ServerLevel serverWorld) {
            Optional<RecipeHolder<DyeingMachineRecipe>> match = entity.matchGetter
                    .getRecipeFor(new DyeingMachineRecipeInput(inventory.getItem(0), inventory.getItem(1),
                            inventory.getItem(2), inventory.getItem(3)), serverWorld);
            if (match.isPresent()) {
                return canInsertAmountIntoOutputSlot(inventory)
                        && canInsertItemIntoOutputSlot(inventory, match.get().value().getResult());
            }
            if (inventory.getItem(2).isEmpty() && !inventory.getItem(1).isEmpty()) {
                return AlphaesUtils.getResultWithoutDye(inventory.getItem(1))
                        .filter(result -> canInsertAmountIntoOutputSlot(inventory)
                                && canInsertItemIntoOutputSlot(inventory, result))
                        .isPresent();
            }
        }
        return false;
    }

    private static void craftItem(Level world, DyeingMachineBlockEntity entity) {
        SimpleContainer inventory = new SimpleContainer(entity.inventory.getContainerSize());
        for (int i = 0; i < entity.inventory.getContainerSize(); i++) {
            inventory.setItem(i, entity.getItem(i));
        }
        if (world instanceof ServerLevel serverWorld) {
            Optional<RecipeHolder<DyeingMachineRecipe>> match = entity.matchGetter
                    .getRecipeFor(new DyeingMachineRecipeInput(inventory.getItem(0), inventory.getItem(1), inventory.getItem(2),
                            inventory.getItem(3)), serverWorld);
            if (match.isPresent()) {
                entity.removeItem(1, 1);
                entity.removeItem(2, 1);
                entity.setItem(3, new ItemStack(match.get().value().getResult().getItem(),
                        entity.getItem(3).getCount() + 1));
                entity.resetProgress();
            } else if (inventory.getItem(2).isEmpty()) {
                AlphaesUtils.getResultWithoutDye(inventory.getItem(1)).ifPresent(result -> {
                    entity.removeItem(1, 1);
                    entity.setItem(3, new ItemStack(result.getItem(),
                            entity.getItem(3).getCount() + 1));
                    entity.resetProgress();
                });
            }
        }
    }

    private void resetProgress() {
        progress = 0;
    }

    private static boolean canInsertItemIntoOutputSlot(SimpleContainer inventory, ItemStack output) {
        return inventory.getItem(3).getItem() == output.getItem() || inventory.getItem(3).isEmpty();
    }

    private static boolean canInsertAmountIntoOutputSlot(SimpleContainer inventory) {
        return inventory.getItem(3).getMaxStackSize() > inventory.getItem(3).getCount();
    }

    @Override
    public @NonNull BlockPositionPayload getScreenOpeningData(@NonNull ServerPlayer serverPlayerEntity) {
        return new BlockPositionPayload(worldPosition);
    }

    public record DyeingMachineRecipeInput(ItemStack fuel, ItemStack resource, ItemStack farba,
                                           ItemStack result) implements RecipeInput {
        @Override
        public @NonNull ItemStack getItem(int slot) {
            return switch (slot) {
                case 0 -> fuel;
                case 1 -> resource;
                case 2 -> farba;
                case 3 -> result;
                default -> throw new IllegalArgumentException("Recipe does not contain slot " + slot);
            };
        }

        @Override
        public int size() {
            return 4;
        }

        @Override
        public boolean isEmpty() {
            return fuel.isEmpty() && resource.isEmpty() && farba.isEmpty() && result.isEmpty();
        }
    }
}
