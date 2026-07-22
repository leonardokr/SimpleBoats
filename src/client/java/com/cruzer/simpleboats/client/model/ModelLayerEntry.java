package com.cruzer.simpleboats.client.model;

import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

public record ModelLayerEntry(
        ModelLayerLocation layer,
        Supplier<LayerDefinition> provider
) {}
