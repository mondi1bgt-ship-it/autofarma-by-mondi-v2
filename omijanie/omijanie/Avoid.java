package autofarma.omijanie;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Box;

// wybiera kierunek najblizszy celu, w ktorym nie ma sciany ani przepasci
class Avoid {
    private static final float[] TURNS = {0, 35, -35, 70, -70, 105, -105, 150, -150};
    private static float kept;
    private static int hold;

    static float yaw(ClientPlayerEntity p, float wanted) {
        if (hold > 0 && free(p, wanted + kept)) {
            hold--;
            return wanted + kept;  // trzymaj objazd, zeby nie skakac lewo-prawo
        }
        for (float turn : TURNS) {
            if (free(p, wanted + turn)) {
                kept = turn;
                hold = turn == 0 ? 0 : 15;
                return wanted + turn;
            }
        }
        return wanted;
    }

    private static boolean free(ClientPlayerEntity p, float yaw) {
        double r = Math.toRadians(yaw);
        for (double step = 0.6; step <= 1.2; step += 0.6) {
            Box box = p.getBoundingBox().offset(-Math.sin(r) * step, 0, Math.cos(r) * step);
            // wolne na wprost albo da sie wskoczyc na blok
            if (!p.getWorld().isSpaceEmpty(p, box.offset(0, 0.05, 0))
                    && !p.getWorld().isSpaceEmpty(p, box.offset(0, 1.1, 0))) return false;
            // pod spodem musi byc grunt (nie dalej niz 3 bloki)
            if (p.getWorld().isSpaceEmpty(p, box.stretch(0, -3.2, 0))) return false;
        }
        return true;
    }
}
