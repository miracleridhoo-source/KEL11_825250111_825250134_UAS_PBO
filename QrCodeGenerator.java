package main.java.view;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Pembuat QR Code (mode byte, level koreksi error M, versi 1-10) tanpa library luar.
 * Class ini murni logika (tidak bergantung JavaFX): hasilnya matriks gelap/terang
 * yang bisa digambar oleh view mana pun.
 */
public final class QrCodeGenerator {
    // Jumlah codeword koreksi error per blok dan jumlah blok untuk level M, indeks 0 = versi 1.
    private static final int[] ECC_PER_BLOCK = {10, 16, 26, 18, 24, 16, 18, 22, 22, 26};
    private static final int[] NUM_BLOCKS = {1, 1, 1, 2, 2, 4, 4, 4, 5, 5};
    private static final int MAX_VERSION = 10;

    private final int version;
    private final int size;
    private final boolean[][] modules;
    private final boolean[][] isFunction;

    private QrCodeGenerator(int version, byte[] dataCodewords) {
        this.version = version;
        this.size = version * 4 + 17;
        this.modules = new boolean[size][size];
        this.isFunction = new boolean[size][size];
        drawFunctionPatterns();
        byte[] all = addEccAndInterleave(dataCodewords);
        drawCodewords(all);
        int best = 0;
        int minPenalty = Integer.MAX_VALUE;
        // Coba 8 pola mask, pakai yang penaltinya paling kecil supaya QR mudah dipindai.
        for (int m = 0; m < 8; m++) {
            applyMask(m);
            drawFormatBits(m);
            int p = penaltyScore();
            if (p < minPenalty) { minPenalty = p; best = m; }
            applyMask(m);
        }
        applyMask(best);
        drawFormatBits(best);
    }

    /** Mengubah teks menjadi QR Code. Melempar IllegalArgumentException kalau teks terlalu panjang. */
    public static QrCodeGenerator encodeText(String text) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        int version = 0;
        for (int v = 1; v <= MAX_VERSION; v++) {
            int capacityBits = numDataCodewords(v) * 8;
            int usedBits = 4 + (v <= 9 ? 8 : 16) + data.length * 8;
            if (usedBits <= capacityBits) { version = v; break; }
        }
        if (version == 0) throw new IllegalArgumentException("Data QR terlalu panjang (" + data.length + " byte).");
        List<Boolean> bits = new ArrayList<>();
        appendBits(bits, 0x4, 4);
        appendBits(bits, data.length, version <= 9 ? 8 : 16);
        for (byte b : data) appendBits(bits, b & 0xFF, 8);
        int capacityBits = numDataCodewords(version) * 8;
        appendBits(bits, 0, Math.min(4, capacityBits - bits.size()));
        appendBits(bits, 0, (8 - bits.size() % 8) % 8);
        for (int pad = 0xEC; bits.size() < capacityBits; pad ^= 0xEC ^ 0x11) appendBits(bits, pad, 8);
        byte[] codewords = new byte[bits.size() / 8];
        for (int i = 0; i < bits.size(); i++) if (bits.get(i)) codewords[i >>> 3] |= 1 << (7 - (i & 7));
        return new QrCodeGenerator(version, codewords);
    }

    public int getSize() { return size; }
    public int getVersion() { return version; }
    /** true = modul gelap. Koordinat di luar matriks dianggap terang (quiet zone). */
    public boolean isDark(int x, int y) { return x >= 0 && x < size && y >= 0 && y < size && modules[y][x]; }

    private static void appendBits(List<Boolean> list, int value, int length) {
        for (int i = length - 1; i >= 0; i--) list.add(((value >>> i) & 1) != 0);
    }

    // ---------- Struktur QR ----------
    private void drawFunctionPatterns() {
        for (int i = 0; i < size; i++) { setFunction(6, i, i % 2 == 0); setFunction(i, 6, i % 2 == 0); }
        drawFinder(3, 3); drawFinder(size - 4, 3); drawFinder(3, size - 4);
        int[] pos = alignmentPositions();
        int n = pos.length;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                if (!((i == 0 && j == 0) || (i == 0 && j == n - 1) || (i == n - 1 && j == 0))) drawAlignment(pos[i], pos[j]);
        drawFormatBits(0);
        drawVersion();
    }

    private void drawFinder(int cx, int cy) {
        for (int dy = -4; dy <= 4; dy++)
            for (int dx = -4; dx <= 4; dx++) {
                int dist = Math.max(Math.abs(dx), Math.abs(dy));
                int x = cx + dx, y = cy + dy;
                if (x >= 0 && x < size && y >= 0 && y < size) setFunction(x, y, dist != 2 && dist != 4);
            }
    }

    private void drawAlignment(int cx, int cy) {
        for (int dy = -2; dy <= 2; dy++)
            for (int dx = -2; dx <= 2; dx++) setFunction(cx + dx, cy + dy, Math.max(Math.abs(dx), Math.abs(dy)) != 1);
    }

    private int[] alignmentPositions() {
        if (version == 1) return new int[0];
        int num = version / 7 + 2;
        int step = (version * 4 + num * 2 + 1) / (num * 2 - 2) * 2;
        int[] result = new int[num];
        result[0] = 6;
        for (int i = num - 1, pos = size - 7; i >= 1; i--, pos -= step) result[i] = pos;
        return result;
    }

    private void drawFormatBits(int mask) {
        int data = mask; // level M = 00, lalu 3 bit mask
        int rem = data;
        for (int i = 0; i < 10; i++) rem = (rem << 1) ^ ((rem >>> 9) * 0x537);
        int bits = ((data << 10) | rem) ^ 0x5412;
        for (int i = 0; i <= 5; i++) setFunction(8, i, bit(bits, i));
        setFunction(8, 7, bit(bits, 6));
        setFunction(8, 8, bit(bits, 7));
        setFunction(7, 8, bit(bits, 8));
        for (int i = 9; i < 15; i++) setFunction(14 - i, 8, bit(bits, i));
        for (int i = 0; i < 8; i++) setFunction(size - 1 - i, 8, bit(bits, i));
        for (int i = 8; i < 15; i++) setFunction(8, size - 15 + i, bit(bits, i));
        setFunction(8, size - 8, true);
    }

    private void drawVersion() {
        if (version < 7) return;
        int rem = version;
        for (int i = 0; i < 12; i++) rem = (rem << 1) ^ ((rem >>> 11) * 0x1F25);
        int bits = (version << 12) | rem;
        for (int i = 0; i < 18; i++) {
            boolean b = bit(bits, i);
            int a = size - 11 + i % 3, c = i / 3;
            setFunction(a, c, b);
            setFunction(c, a, b);
        }
    }

    private void setFunction(int x, int y, boolean dark) { modules[y][x] = dark; isFunction[y][x] = true; }
    private static boolean bit(int value, int i) { return ((value >>> i) & 1) != 0; }

    // ---------- Data dan koreksi error (Reed-Solomon) ----------
    private static int numRawModules(int ver) {
        int result = (16 * ver + 128) * ver + 64;
        if (ver >= 2) {
            int num = ver / 7 + 2;
            result -= (25 * num - 10) * num - 55;
            if (ver >= 7) result -= 36;
        }
        return result;
    }

    private static int numDataCodewords(int ver) {
        return numRawModules(ver) / 8 - ECC_PER_BLOCK[ver - 1] * NUM_BLOCKS[ver - 1];
    }

    private byte[] addEccAndInterleave(byte[] data) {
        int blocks = NUM_BLOCKS[version - 1], eccLen = ECC_PER_BLOCK[version - 1];
        int raw = numRawModules(version) / 8;
        int shortBlocks = blocks - raw % blocks, shortLen = raw / blocks;
        byte[][] result = new byte[blocks][];
        byte[] divisor = rsDivisor(eccLen);
        for (int i = 0, k = 0; i < blocks; i++) {
            byte[] dat = Arrays.copyOfRange(data, k, k + shortLen - eccLen + (i < shortBlocks ? 0 : 1));
            k += dat.length;
            byte[] ecc = rsRemainder(dat, divisor);
            byte[] block = Arrays.copyOf(dat, shortLen + 1);
            System.arraycopy(ecc, 0, block, block.length - eccLen, eccLen);
            result[i] = block;
        }
        byte[] out = new byte[raw];
        for (int i = 0, k = 0; i < result[0].length; i++)
            for (int j = 0; j < blocks; j++)
                if (i != shortLen - eccLen || j >= shortBlocks) out[k++] = result[j][i];
        return out;
    }

    private static byte[] rsDivisor(int degree) {
        byte[] result = new byte[degree];
        result[degree - 1] = 1;
        int root = 1;
        for (int i = 0; i < degree; i++) {
            for (int j = 0; j < degree; j++) {
                result[j] = (byte) gfMul(result[j] & 0xFF, root);
                if (j + 1 < degree) result[j] ^= result[j + 1];
            }
            root = gfMul(root, 0x02);
        }
        return result;
    }

    private static byte[] rsRemainder(byte[] data, byte[] divisor) {
        byte[] result = new byte[divisor.length];
        for (byte b : data) {
            int factor = (b ^ result[0]) & 0xFF;
            System.arraycopy(result, 1, result, 0, result.length - 1);
            result[result.length - 1] = 0;
            for (int i = 0; i < result.length; i++) result[i] ^= gfMul(divisor[i] & 0xFF, factor);
        }
        return result;
    }

    private static int gfMul(int x, int y) {
        int z = 0;
        for (int i = 7; i >= 0; i--) {
            z = (z << 1) ^ ((z >>> 7) * 0x11D);
            z ^= ((y >>> i) & 1) * x;
        }
        return z;
    }

    private void drawCodewords(byte[] data) {
        int i = 0;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int vert = 0; vert < size; vert++) {
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    boolean upward = ((right + 1) & 2) == 0;
                    int y = upward ? size - 1 - vert : vert;
                    if (!isFunction[y][x] && i < data.length * 8) {
                        modules[y][x] = bit(data[i >>> 3], 7 - (i & 7));
                        i++;
                    }
                }
            }
        }
    }

    // ---------- Mask dan penalti ----------
    private void applyMask(int mask) {
        for (int y = 0; y < size; y++)
            for (int x = 0; x < size; x++) {
                boolean invert = switch (mask) {
                    case 0 -> (x + y) % 2 == 0;
                    case 1 -> y % 2 == 0;
                    case 2 -> x % 3 == 0;
                    case 3 -> (x + y) % 3 == 0;
                    case 4 -> (x / 3 + y / 2) % 2 == 0;
                    case 5 -> x * y % 2 + x * y % 3 == 0;
                    case 6 -> (x * y % 2 + x * y % 3) % 2 == 0;
                    default -> ((x + y) % 2 + x * y % 3) % 2 == 0;
                };
                if (invert && !isFunction[y][x]) modules[y][x] = !modules[y][x];
            }
    }

    private int penaltyScore() {
        int penalty = 0;
        // Deret warna sama (baris dan kolom), blok 2x2, dan pola mirip finder.
        for (int a = 0; a < size; a++) {
            for (int dir = 0; dir < 2; dir++) {
                int run = 1;
                for (int b = 1; b < size; b++) {
                    boolean same = get(dir, a, b) == get(dir, a, b - 1);
                    if (same) { run++; if (run == 5) penalty += 3; else if (run > 5) penalty++; }
                    else run = 1;
                }
                for (int b = 0; b + 10 < size; b++) {
                    if (finderLike(dir, a, b)) penalty += 40;
                }
            }
        }
        for (int y = 0; y < size - 1; y++)
            for (int x = 0; x < size - 1; x++) {
                boolean c = modules[y][x];
                if (c == modules[y][x + 1] && c == modules[y + 1][x] && c == modules[y + 1][x + 1]) penalty += 3;
            }
        int dark = 0;
        for (boolean[] row : modules) for (boolean m : row) if (m) dark++;
        int total = size * size;
        int k = (Math.abs(dark * 20 - total * 10) + total - 1) / total - 1;
        return penalty + Math.max(0, k) * 10;
    }

    private boolean get(int dir, int a, int b) { return dir == 0 ? modules[a][b] : modules[b][a]; }

    private boolean finderLike(int dir, int a, int b) {
        boolean[] p1 = {true, false, true, true, true, false, true, false, false, false, false};
        boolean[] p2 = {false, false, false, false, true, false, true, true, true, false, true};
        boolean m1 = true, m2 = true;
        for (int i = 0; i < 11; i++) {
            boolean v = get(dir, a, b + i);
            if (v != p1[i]) m1 = false;
            if (v != p2[i]) m2 = false;
        }
        return m1 || m2;
    }
}
