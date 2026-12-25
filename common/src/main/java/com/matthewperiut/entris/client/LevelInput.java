package com.matthewperiut.entris.client;

import com.mojang.blaze3d.platform.InputConstants;

public class LevelInput {
    // Indexed by digit; the key codes are not contiguous on every version.
    private static final int[] DIGITS = {
            InputConstants.KEY_0, InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3, InputConstants.KEY_4,
            InputConstants.KEY_5, InputConstants.KEY_6, InputConstants.KEY_7, InputConstants.KEY_8, InputConstants.KEY_9};
    private static final int[] NUMPAD = {
            InputConstants.KEY_NUMPAD0, InputConstants.KEY_NUMPAD1, InputConstants.KEY_NUMPAD2, InputConstants.KEY_NUMPAD3,
            InputConstants.KEY_NUMPAD4, InputConstants.KEY_NUMPAD5, InputConstants.KEY_NUMPAD6, InputConstants.KEY_NUMPAD7,
            InputConstants.KEY_NUMPAD8, InputConstants.KEY_NUMPAD9};

    private String text = "";

    public void input(int key) {
        for (int digit = 0; digit < 10; digit++)
            if ((key == DIGITS[digit] || key == NUMPAD[digit]) && text.length() < 2)
                text += digit;
        if (key == InputConstants.KEY_BACKSPACE && !text.isEmpty())
            text = text.substring(0, text.length() - 1);
        if (number() > 30)
            text = "30";
    }

    public String text() {
        return text;
    }

    public int number() {
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }
}
