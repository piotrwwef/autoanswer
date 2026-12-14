package pl.autoanswer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.concurrent.ThreadLocalRandom;

public class AutoAnswerMod implements ClientModInitializer {
    /** Opoznienie odpowiedzi w ms (losowe z zakresu), zeby nie odpowiadac w 0,1 s. */
    static final int MIN_DELAY_MS = 1200;
    static final int MAX_DELAY_MS = 2700;

    static volatile boolean enabled = true;
    private static String lastAnswered = "";
    private static long lastTime = 0;

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!enabled || overlay) return;
            handle(message.getString());
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, ts) -> {
            if (!enabled) return;
            handle(message.getString());
        });

        // /autoanswer  -> wlacza/wylacza moda
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("autoanswer").executes(ctx -> {
                enabled = !enabled;
                ctx.getSource().sendFeedback(Text.literal("AutoAnswer: " + (enabled ? "WLACZONY" : "WYLACZONY")));
                return 1;
            })));
    }

    private static void handle(String text) {
        String answer = Solver.solve(text);
        if (answer == null) return;

        // to samo ogloszenie nie moze odpalic dwa razy (GAME + CHAT)
        long now = System.currentTimeMillis();
        String key = text.trim();
        synchronized (AutoAnswerMod.class) {
            if (key.equals(lastAnswered) && now - lastTime < 5000) return;
            lastAnswered = key;
            lastTime = now;
        }

        long delay = ThreadLocalRandom.current().nextLong(MIN_DELAY_MS, MAX_DELAY_MS + 1);
        Thread t = new Thread(() -> {
            try { Thread.sleep(delay); } catch (InterruptedException ignored) { return; }
            MinecraftClient mc = MinecraftClient.getInstance();
            mc.execute(() -> {
                if (enabled && mc.player != null && mc.player.networkHandler != null) {
                    mc.player.networkHandler.sendChatMessage(answer);
                }
            });
        }, "AutoAnswer");
        t.setDaemon(true);
        t.start();
    }
}
