package com.orange;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public static class Setting {
        public final String name;
        public final String[] options;
        public int index;

        Setting(String name, String... options) {
            this.name = name;
            this.options = options;
        }

        public String value() { return options[index]; }
        public void next() { index = (index + 1) % options.length; }
    }

    public final String name;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    public boolean open;
    public float anim;

    Module(String name) { this.name = name; }

    Module with(String setting, String... options) {
        settings.add(new Setting(setting, options));
        return this;
    }

    public static final List<Module> ALL = List.of(
        new Module("Player ESP").with("Tracers", "On", "Off"),
        new Module("Block ESP").with("Tracers", "On", "Off"),
        new Module("Storage Alert").with("Sound", "On", "Off"),
        new Module("Spawner Beam"),
        new Module("Sus Chunk Finder"),
        new Module("Chunk Finder"),
        new Module("Auto Mine").with("Auto Eat", "On", "Off").with("Auto Totem", "On", "Off"),
        new Module("Skybox").with("Sky", "Aurora", "Sunset", "Purple/Pink"));
}
