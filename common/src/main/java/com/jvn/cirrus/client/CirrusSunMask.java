package com.jvn.cirrus.client;

import com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer;

public interface CirrusSunMask {
    boolean cirrus$beginSunMask(RenderedBuffer sunMesh);

    void cirrus$endSunMask();
}
