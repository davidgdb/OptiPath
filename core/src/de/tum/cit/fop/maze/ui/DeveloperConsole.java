package de.tum.cit.fop.maze.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.screens.GameScreen;

import java.util.HashMap;
import java.util.Map;

public class DeveloperConsole extends Table {
    private final GameScreen screen;
    private final Player player;
    private final Label logLabel;
    private final TextField inputField;
    private final ScrollPane scrollPane;
    private boolean consoleUsed = false;

    private final Map<String, ConsoleCommand> commandMap;

    @FunctionalInterface
    private interface ConsoleCommand {
        void execute(String[] args);
    }

    public DeveloperConsole(Skin skin, GameScreen screen, Player player) {
        super(skin);
        this.screen = screen;
        this.player = player;
        this.commandMap = new HashMap<>();

        // Setup UI
        setBackground(skin.newDrawable("white", 0, 0, 0, 0.8f));
        setFillParent(true);
        top().left();

        // Log Area
        logLabel = new Label("Developer Console\nType 'help' for commands.\n", skin);
        logLabel.setAlignment(Align.bottomLeft);
        logLabel.setWrap(true);
        logLabel.setColor(Color.WHITE);
        logLabel.setFontScale(0.7f);

        Table innerTable = new Table() {
            @Override
            public float getPrefHeight() {
                float h = super.getPrefHeight();
                if (getParent() instanceof ScrollPane) {
                    return Math.max(h, ((ScrollPane) getParent()).getHeight());
                }
                return h;
            }
        };
        innerTable.add(logLabel).expand().bottom().left().fillX();

        scrollPane = new ScrollPane(innerTable, skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);

        // Input Area
        inputField = new TextField("", skin);
        inputField.setMessageText("Enter command...");

        // Layout
        add(scrollPane).expand().fill().pad(10).row();
        add(inputField).fillX().pad(10).height(40);

        // Input Listener
        inputField.setTextFieldListener((textField, c) -> {
            if (c == '\r' || c == '\n') {
                processCommand(textField.getText());
                textField.setText("");
            }
        });

        // Close on Escape
        addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ESCAPE) {
                    toggle();
                    return true;
                }
                return false;
            }
        });

        registerCommands();
        setVisible(false);
    }

    private void registerCommands() {
        commandMap.put("god", args -> {
            player.setGodMode(!player.isGodMode());
            log("God Mode: " + (player.isGodMode() ? "ON" : "OFF"));
        });

        commandMap.put("noclip", args -> {
            player.setNoclip(!player.isNoclip());
            log("Noclip: " + (player.isNoclip() ? "ON" : "OFF"));
        });

        commandMap.put("killall", args -> {
            screen.killAllEnemies();
            log("Enemies cleared.");
        });

        commandMap.put("getkey", args -> {
            player.setHasKey(true);
            log("Key added.");
        });

        commandMap.put("speed", args -> {
            if (args.length > 1) {
                try {
                    String val = args[1].toLowerCase().replace("f", "");
                    float speed = Float.parseFloat(val);
                    player.setSpeed(speed);
                    log("Speed set to " + speed);
                } catch (NumberFormatException e) {
                    log("Invalid number format.");
                }
            } else {
                log("Usage: speed <value>");
            }
        });

        commandMap.put("help", args -> {
            log("Available commands: " + String.join(", ", commandMap.keySet()));
        });
    }

    private void processCommand(String command) {
        if (command.trim().isEmpty()) return;

        log("> " + command);
        String[] parts = command.trim().split("\\s+");
        String cmd = parts[0].toLowerCase();

        if (commandMap.containsKey(cmd)) {
            if (!cmd.equals("help")) {
                consoleUsed = true;
            }

            try {
                commandMap.get(cmd).execute(parts);
            } catch (Exception e) {
                log("Error executing command: " + e.getMessage());
            }
        } else {
            log("Unknown command: " + cmd);
        }
    }

    private void log(String message) {
        logLabel.setText(logLabel.getText() + "\n" + message);
        
        // Ensure UI updates on the next frame
        Gdx.app.postRunnable(() -> {
            scrollPane.layout();
            scrollPane.setScrollPercentY(1f); // Scroll to bottom
        });
    }

    public void toggle() {
        setVisible(!isVisible());
        if (isVisible()) {
            getStage().setKeyboardFocus(inputField);
            inputField.setText("");
        } else {
            getStage().setKeyboardFocus(null);
        }
    }

    public boolean isConsoleUsed() {
        return consoleUsed;
    }
}