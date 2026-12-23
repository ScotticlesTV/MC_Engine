package net.scotticles.mcengine.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import foundry.veil.api.client.render.light.data.LightData;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.scotticles.mcengine.lights.LightDataManager;
import net.scotticles.mcengine.lights.LightsManager;
import net.scotticles.mcengine.lights.lightdata.MCEAreaLightData;
import net.scotticles.mcengine.lights.lightdata.MCEDirectionalLightData;
import net.scotticles.mcengine.lights.lightdata.MCEPointLightData;
import net.scotticles.mcengine.lights.lightdata.MCESpotLightData;
import net.scotticles.mcengine.networking.lights.payloads.LoadLightsDataPayload;
import net.scotticles.mcengine.networking.lights.payloads.lightprofiles.SyncLightProfileEditorPayload;
import net.scotticles.mcengine.networking.lights.payloads.lights.SyncLightDataPayload;
import net.scotticles.mcengine.settings.MCEngineServerSettings;

import java.util.ArrayList;
import java.util.List;

public class LightCommands {

    public static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                CommandManager.literal("lightprofile")
                    .requires(source -> source.hasPermissionLevel(2)) // OP level 2 required
                    .then(CommandManager.argument("action", StringArgumentType.word())
                        .suggests((CommandContext<ServerCommandSource> context, SuggestionsBuilder builder) -> {
                            builder.suggest("save");
                            builder.suggest("load");
                            return builder.buildFuture();
                        })
                            .then(CommandManager.argument("profile_name", StringArgumentType.word())
                                .executes(context -> {
                                // Get the argument values as variables.
                                String action = StringArgumentType.getString(context, "action");
                                String profileName = StringArgumentType.getString(context, "profile_name");

                                // Run Command Logic
                                if (action.equals("save")) {

//                                    ClientPlayNetworking.send(new SaveLightsDataPayload(profileName));
                                    if (LightDataManager.saveLP(LightsManager.activeAreaLights, LightsManager.activePointLights, LightsManager.activeDirectionalLights, LightsManager.activeSpotLights, context.getSource().getServer(), profileName)) {
                                        if (!LightsManager.lightProfileNames.contains(profileName)) {
                                            LightDataManager.detectLPNames(context.getSource().getServer());
                                            SyncLightProfileEditorPayload syncPayload = new SyncLightProfileEditorPayload(new ArrayList<>(LightsManager.lightProfileNames), MCEngineServerSettings.lastLPLoaded);
                                            for (ServerPlayerEntity player : context.getSource().getServer().getPlayerManager().getPlayerList()) {
                                                ServerPlayNetworking.send(player, syncPayload);
                                            }
                                        }
                                    }

                                } else if (action.equals("load")) {

//                                    ClientPlayNetworking.send(new LoadLightsDataPayload(profileName));


                                    List<List<LightData>> lights = LightDataManager.loadLP(context.getSource().getServer(), profileName);

                                    if (lights != null) {
                                        List<MCEAreaLightData> areaLights = new ArrayList<>();
                                        List<MCEPointLightData> pointLights = new ArrayList<>();
                                        List<MCEDirectionalLightData> directionalLights = new ArrayList<>();
                                        List<MCESpotLightData> spotLights = new ArrayList<>();

                                        // Separate each Light type into its corresponding tracked light list
                                        for (LightData areaLight : lights.get(0)) {
                                            areaLights.add((MCEAreaLightData) areaLight);
                                        }
                                        for (LightData pointLight : lights.get(1)) {
                                            pointLights.add((MCEPointLightData) pointLight);
                                        }
                                        for (LightData directionalLight : lights.get(2)) {
                                            directionalLights.add((MCEDirectionalLightData) directionalLight);
                                        }
                                        for (LightData spotLight : lights.get(3)) {
                                            spotLights.add((MCESpotLightData) spotLight);
                                        }

                                        LightsManager.clearLights();
                                        LightsManager.activeAreaLights.addAll(areaLights);
                                        LightsManager.activePointLights.addAll(pointLights);
                                        LightsManager.activeDirectionalLights.addAll(directionalLights);
                                        LightsManager.activeSpotLights.addAll(spotLights);

                                        SyncLightDataPayload syncLightsPayload = new SyncLightDataPayload(LightsManager.activeAreaLights, LightsManager.activePointLights, LightsManager.activeDirectionalLights, LightsManager.activeSpotLights);
                                        SyncLightProfileEditorPayload syncLPEPayload = new SyncLightProfileEditorPayload((ArrayList<String>) LightsManager.lightProfileNames, profileName);
                                        for (ServerPlayerEntity player : context.getSource().getServer().getPlayerManager().getPlayerList()) {
                                            ServerPlayNetworking.send(player, syncLightsPayload);
                                            ServerPlayNetworking.send(player, syncLPEPayload);
                                        }
                                    }
                                }
                                return 1;
                                })
                            )
                    )
            );
        });
    }
}