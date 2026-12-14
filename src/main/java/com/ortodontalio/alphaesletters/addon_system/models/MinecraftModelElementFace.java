package com.ortodontalio.alphaesletters.addon_system.models;

public class MinecraftModelElementFace {
    private int[] uv;
    private int tintindex = 0;
    private String texture = "#2";

    public MinecraftModelElementFace() {
    }

    public MinecraftModelElementFace(int[] uv) {
        this.uv = uv;
    }

    public int[] getUv() {
        return uv;
    }

    public void setUv(int[] uv) {
        this.uv = uv;
    }

    public int getTintindex() {
        return tintindex;
    }

    public void setTintindex(int tintindex) {
        this.tintindex = tintindex;
    }

    public String getTexture() {
        return texture;
    }

    public void setTexture(String texture) {
        this.texture = texture;
    }
}
