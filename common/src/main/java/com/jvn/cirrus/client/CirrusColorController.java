package com.jvn.cirrus.client;

import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ColorController;
import java.awt.Color;

final class CirrusColorController extends ColorController {
    CirrusColorController(Option<Color> option) {
        super(option);
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> dimension) {
        return new ColorControllerElement(this, screen, dimension) {
            @Override
            public boolean onMouseClicked(double mouseX, double mouseY, int button) {
                // let the reset button handle clicks on the picker's right edge
                return mouseX < getDimension().xLimit() && isMouseOver(mouseX, mouseY)
                        && super.onMouseClicked(mouseX, mouseY, button);
            }
        };
    }
}
