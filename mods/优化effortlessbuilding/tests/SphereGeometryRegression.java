import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import neoforge.nl.requios.effortlessbuilding.buildmode.buildmodes.Sphere;

/** Runs against the actual NeoForge mod classes; no Minecraft world is started. */
public final class SphereGeometryRegression {
    private static int checks;
    private static void require(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }
    private static Set<BlockPos> generate(int rx, int ry, int rz, boolean hollow,
            int cx, int cy, int cz, boolean reverse) {
        var blocks = new ArrayList<BlockPos>();
        int sign = reverse ? -1 : 1;
        if (hollow) Sphere.addHollowSphereBlocks(blocks,
                cx-sign*rx, cy-sign*ry, cz-sign*rz, cx+sign*rx, cy+sign*ry, cz+sign*rz,
                cx, cy, cz, rx, ry, rz);
        else Sphere.addSphereBlocks(blocks,
                cx-sign*rx, cy-sign*ry, cz-sign*rz, cx+sign*rx, cy+sign*ry, cz+sign*rz,
                cx, cy, cz, rx, ry, rz);
        var set = new HashSet<>(blocks);
        require(set.size() == blocks.size(), "Duplicate positions");
        return set;
    }
    private static Set<BlockPos> swapXY(Set<BlockPos> blocks) {
        var result = new HashSet<BlockPos>();
        for (var p : blocks) result.add(new BlockPos(p.getY(), p.getX(), p.getZ()));
        return result;
    }
    public static void main(String[] args) {
        float xSide = Sphere.calculateSpheroidRadius(0, 0, 0, 10, 6, 10, 8, 3, 0);
        float zSide = Sphere.calculateSpheroidRadius(0, 0, 0, 10, 6, 10, 0, 3, 8);
        require(Math.abs(xSide-zSide) < 0.00001, "XZ radius symmetry: " + xSide + " vs " + zSide);
        require(Math.abs(xSide-Math.sqrt(73/0.89)) < 0.00001, "Analytical ellipsoid ray intersection");
        for (boolean hollow : new boolean[]{false, true}) {
            var blocks = generate(10, 6, 10, hollow, 0, 0, 0, false);
            require(blocks.contains(new BlockPos(8, 3, 0)) && blocks.contains(new BlockPos(0, 3, 8)),
                    "Regression: both side blocks must exist (hollow=" + hollow + ")");
            for (var p : blocks) {
                require(blocks.contains(new BlockPos(p.getZ(), p.getY(), p.getX())), "XZ voxel symmetry");
                require(blocks.contains(new BlockPos(-p.getX(), p.getY(), p.getZ())), "X reflection");
                require(blocks.contains(new BlockPos(p.getX(), -p.getY(), p.getZ())), "Y reflection");
                require(blocks.contains(new BlockPos(p.getX(), p.getY(), -p.getZ())), "Z reflection");
            }
            require(swapXY(blocks).equals(generate(6, 10, 10, hollow, 0, 0, 0, false)), "XYZ axis permutation");
            require(blocks.equals(generate(10, 6, 10, hollow, 0, 0, 0, true)), "Reverse selection order");
            var moved = generate(10, 6, 10, hollow, -100, 20, 75, false);
            var translatedBack = new HashSet<BlockPos>();
            for (var p : moved) translatedBack.add(p.offset(100, -20, -75));
            require(blocks.equals(translatedBack), "Translation including negative coordinates");
            require(blocks.contains(BlockPos.ZERO) != hollow, "Solid/hollow center");
        }
        var solid = generate(10, 6, 10, false, 0, 0, 0, false);
        var shell = generate(10, 6, 10, true, 0, 0, 0, false);
        require(solid.containsAll(shell), "Shell must be a subset of the solid");
        require(Math.abs(Sphere.calculateSpheroidRadius(0,0,0,10,6,4,7,0,0)-10) < 0.00001, "X semiaxis");
        require(Math.abs(Sphere.calculateSpheroidRadius(0,0,0,10,6,4,0,7,0)-6) < 0.00001, "Y semiaxis");
        require(Math.abs(Sphere.calculateSpheroidRadius(0,0,0,10,6,4,0,0,7)-4) < 0.00001, "Z semiaxis");
        require(Float.isFinite(Sphere.calculateSpheroidRadius(0,0,0,5,0,5,3,0,4)), "Collapsed axis must remain finite");
        require(Sphere.calculateSpheroidRadius(0,0,0,5,0,5,0,1,0) == 0, "Point outside collapsed plane");
        require(generate(0,0,0,false,0,0,0,false).equals(Set.of(BlockPos.ZERO)), "Point selection solid");
        require(generate(0,0,0,true,0,0,0,false).equals(Set.of(BlockPos.ZERO)), "Point selection hollow");
        var half = new ArrayList<BlockPos>();
        Sphere.addHollowSphereBlocks(half,-4,-2,-4,5,3,5,0.5F,0.5F,0.5F,4.5F,2.5F,4.5F);
        var halfSet = new HashSet<>(half);
        require(!halfSet.isEmpty(), "Half-block center must generate a shell");
        for (var p : halfSet) {
            require(halfSet.contains(new BlockPos(1-p.getX(),p.getY(),p.getZ())), "Half-center reflection");
            require(halfSet.contains(new BlockPos(p.getZ(),p.getY(),p.getX())), "Half-center XZ symmetry");
        }
        System.out.println("PASS: " + checks + " assertions; solid=" + solid.size() + ", hollow=" + shell.size());
    }
}
