package com.thesummoner.data;


import java.util.UUID;

public class SummonerProfile {

    private int fulfilmentLevel = 5;
    private int xpPoints = 0;
    private int mana = 0;

    private boolean hasDemon = false;
    private String demonSpecies = "the_summoner:salamander";
    private String demonName = "Ignatius";
    private int demonClass = 2;
    private float demonHealth = 24.0F;
    private float demonMaxHealth = 24.0F;
    private boolean infused = true;

    private transient UUID activeDemonEntityUuid;

    public int getFulfilmentLevel() {
        return fulfilmentLevel;
    }

    public int getUsedFulfilment() {
        return hasDemon ? demonClass : 0;
    }

    public int getMaxMana() {
        if (!hasDemon) return 0;
        return demonClass * 20 + (fulfilmentLevel * 2);
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(getMaxMana(), mana));
    }

    public boolean consumeMana(int amount) {
        if (this.mana < amount) return false;
        this.mana -= amount;
        return true;
    }

    public void addSpellExperience(int amount) {
        this.xpPoints += amount;
        while (this.xpPoints >= 100 && this.fulfilmentLevel < 100) {
            this.xpPoints -= 100;
            this.fulfilmentLevel++;
        }
    }

    public boolean hasDemon() {
        return hasDemon;
    }

    public void bindDemon(String species, String name, int demonClass, float currentHp, float maxHp, boolean startsInfused) {
        this.hasDemon = true;
        this.demonSpecies = species;
        this.demonName = name;
        this.demonClass = demonClass;
        this.demonHealth = currentHp;
        this.demonMaxHealth = maxHp;
        this.infused = startsInfused;
        this.mana = getMaxMana();
    }

    public void releaseDemon() {
        this.hasDemon = false;
        this.infused = true;
        this.mana = 0;
        this.activeDemonEntityUuid = null;
    }

    public String getDemonSpecies() {
        return demonSpecies;
    }

    public String getDemonName() {
        return demonName;
    }

    public void setDemonName(String demonName) {
        this.demonName = demonName;
    }

    public int getDemonClass() {
        return demonClass;
    }

    public float getDemonHealth() {
        return demonHealth;
    }

    public void setDemonHealth(float demonHealth) {
        this.demonHealth = Math.max(1.0F, Math.min(demonMaxHealth, demonHealth));
    }

    public float getDemonMaxHealth() {
        return demonMaxHealth;
    }

    public boolean isInfused() {
        return infused;
    }

    public void setInfused(boolean infused) {
        this.infused = infused;
    }

    public UUID getActiveDemonEntityUuid() {
        return activeDemonEntityUuid;
    }

    public void setActiveDemonEntityUuid(UUID activeDemonEntityUuid) {
        this.activeDemonEntityUuid = activeDemonEntityUuid;
    }
}
