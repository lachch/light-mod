package webcamlight.modid;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Lightmod implements ModInitializer {

    public static final String MOD_ID = "light-mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static MinecraftServer server;

    @Override
    public void onInitialize() {

        LOGGER.info("Light Mod Started");

        ServerLifecycleEvents.SERVER_STARTED.register(s -> {
            server = s;
        });

        Thread thread = new Thread(() -> {

            String lastState = "";

            while (true) {
                try {

                    BufferedReader reader = new BufferedReader(
                        new FileReader("C:/Users/Lachc/light.txt")
                    );

                    String state = reader.readLine();
                    reader.close();

                    if (state == null) continue;

                    state = state.trim();

                    if (!state.equals(lastState)) {

                        LOGGER.info("Light State changed to: " + state);
                        lastState = state;

                        if (server != null) {

                            for (ServerPlayer player : server.getPlayerList().getPlayers()) {

                                player.removeAllEffects();

                                if (state.equals("DARK")) {

                                    player.addEffect(new MobEffectInstance(
                                        MobEffects.BLINDNESS, 100, 0));

                                    player.addEffect(new MobEffectInstance(
                                        MobEffects.SLOWNESS, 100, 0));

                                    player.addEffect(new MobEffectInstance(
                                        MobEffects.WEAKNESS, 100, 0));

                                } 
                                else if (state.equals("BRIGHT")) {

                                    player.addEffect(new MobEffectInstance(
                                        MobEffects.SPEED, 100, 1));

                                    player.addEffect(new MobEffectInstance(
                                        MobEffects.NIGHT_VISION, 300, 0));

                                    player.addEffect(new MobEffectInstance(
                                        MobEffects.HASTE, 100, 0));

                                } 
                                else if (state.equals("MEDIUM")) {

                                    LOGGER.info("Normal lighting conditions");
                                }
                            }
                        }
                    }

                    Thread.sleep(500);

                } catch (IOException | InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        thread.setDaemon(true);
        thread.start();
    }
}