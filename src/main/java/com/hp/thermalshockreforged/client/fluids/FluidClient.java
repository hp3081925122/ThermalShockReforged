package com.hp.thermalshockreforged.client.fluids;

import com.hp.thermalshockreforged.ThermalShockReforged;
import com.hp.thermalshockreforged.content.fluids.FluidContent;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.model.DynamicFluidContainerModel;

public final class FluidClient {
    private FluidClient() { }
    public static void extensions(com.hp.thermalshockreforged.client.ClientBindings event) {
        event.registerFluidType(new Textures("springel", "springel32"), FluidContent.SPRINGELATIN_TYPE.get());
        event.registerFluidType(new Textures("bloodrubicon", "bloodrubicon"), FluidContent.BLOOD_TYPE.get());
    }
    public static void colors(RegisterColorHandlersEvent.Item event) {
        event.register(new DynamicFluidContainerModel.Colors(), FluidContent.SPRINGELATIN_BUCKET.get(), FluidContent.BLOOD_BUCKET.get());
    }
    public static void layers() {
        ItemBlockRenderTypes.setRenderLayer(FluidContent.SPRINGELATIN.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(FluidContent.FLOWING_SPRINGELATIN.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(FluidContent.BLOOD.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(FluidContent.FLOWING_BLOOD.get(), RenderType.translucent());
    }
    private record Textures(String still, String flowing) implements IClientFluidTypeExtensions {
        @Override public ResourceLocation getStillTexture() { return new ResourceLocation(ThermalShockReforged.MOD_ID, "block/" + still); }
        @Override public ResourceLocation getFlowingTexture() { return new ResourceLocation(ThermalShockReforged.MOD_ID, "block/" + flowing); }
    }
}
