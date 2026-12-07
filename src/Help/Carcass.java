package Help;

import java.awt.Color;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

// Et ådsel er en blokerende entitet, som opstår hvor et dyr døde.
// Det kan spises af kødædere, og det rådner væk med tiden.
public class Carcass implements Actor, DynamicDisplayInformationProvider, Entity {
    public static final int DEFAULT_MEAT = 50;

    private int meat;        // hvor meget kød der er tilbage
    private int stepsLeft;   // hvor mange steps før ådslet er rådnet helt væk

    public Carcass(int meat) {
        this.meat = meat;
        this.stepsLeft = 2 * World.getTotalDayDuration();
    }

    @Override
    public void act(World world) {
        // Ådslet kan allerede være spist op i dette step
        if (!world.contains(this)) return;

        stepsLeft--;
        if (stepsLeft <= 0) {
            world.delete(this); // nedbrudt, selvom det ikke er spist
        }
    }

    // Returnerer hvor meget energi der blev spist. Forsvinder når alt kødet er væk.
    public int eat(World world, int bite) {
        int eaten = Math.min(bite, meat);
        meat -= eaten;

        if (meat <= 0) {
            world.delete(this);
        }
        return eaten;
    }

    @Override
    public boolean getNonBlockingStatus() {
        return false;
    }

    @Override
    public DisplayInformation getInformation() {
        String image_key;
        if (meat >= 50) {
            image_key = "carcass";
        } else {
            image_key = "carcass-small";
        }
        return new DisplayInformation(Color.DARK_GRAY, image_key);
    }
}