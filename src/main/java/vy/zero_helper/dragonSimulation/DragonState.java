package vy.zero_helper.dragonSimulation;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;


public class DragonState {
    public Vec3 position;
    public Vec3 deltaMovement;
    public float yRot;

    // for phase instance
    public Vec3 targetLocation;
    private float yRotA;
    private boolean inWall;
//    private AABB bb;
    public Vec3 headPos;
    public Vec3 neckPos;
    public Vec3 bodyPos;

    public int posPointer;
    public double[][] positions = new double[16][3];

    private final Long2BooleanOpenHashMap wallCache;

    public DragonState(EnderDragon dragon, Long2BooleanOpenHashMap wallCache) {
        this.position = dragon.position();
        this.deltaMovement = dragon.getDeltaMovement();
        this.yRot = dragon.yRot;
        this.targetLocation = dragon.getPhaseManager().getCurrentPhase().getFlyTargetLocation(); //TODO: deal with wrong phase type
        this.yRotA = dragon.yRotA;
        this.inWall = dragon.inWall;
        this.headPos = dragon.head.position();
        this.neckPos = dragon.neck.position();
        this.bodyPos = dragon.body.position();
        this.posPointer = 15;
        for(int i = 0; i < 15; i++) {
            positions[15-i] = dragon.getLatencyPos(i, 1.0F);
        }
        if (wallCache == null) wallCache = new Long2BooleanOpenHashMap(1024);
        this.wallCache = wallCache;
    }

    public DragonState(EnderDragon dragon) {
        this(dragon, null);
    }
    public DragonState(DragonState state) {
        this.position = new Vec3(state.position.x, state.position.y, state.position.z);
        this.deltaMovement = new Vec3(state.deltaMovement.x, state.deltaMovement.y, state.deltaMovement.z);
        this.yRot = state.yRot;
        this.targetLocation = state.targetLocation != null ? new Vec3(state.targetLocation.x, state.targetLocation.y, state.targetLocation.z) : null;
        this.yRotA = state.yRotA;
        this.inWall = state.inWall;
        this.headPos = new Vec3(state.headPos.x, state.headPos.y, state.headPos.z);
        this.neckPos = new Vec3(state.neckPos.x, state.neckPos.y, state.neckPos.z);
        this.bodyPos = new Vec3(state.bodyPos.x, state.bodyPos.y, state.bodyPos.z);
        this.posPointer = state.posPointer;
        this.positions = new double[16][3];
        for (int i = 0; i < 16; i++) {
            this.positions[i] = state.positions[i].clone();
        }
        this.wallCache = new Long2BooleanOpenHashMap(state.wallCache);
    }

    public final boolean tick(LevelReader level) {
        //flap time stuff
        this.yRot = Mth.wrapDegrees(this.yRot); // TODO: Reduce this
        // phase.doServerTick
        double d = this.targetLocation == null ? (double)0.0F : this.targetLocation.distanceToSqr(this.position.x, this.position.y, this.position.z);
        if (d < (double)100.0F || d > (double)22500.0F)
//        if (d < (double)100.0F || d > (double)22500.0F || this.dragon.horizontalCollision || this.dragon.verticalCollision)
            return false;
        // Vec3 vec32 = targetLocation
        double dx = targetLocation.x - position.x;
        double dy = targetLocation.y - position.y;
        double dz = targetLocation.z - position.z;
        double l = dx * dx + dy * dy + dz * dz;
        float m = 0.6F;
        double dxz = Mth.sqrt(dx * dx + dz * dz);
        if (dxz > (double) 0.0F)
            dy = Mth.clamp(dy / dxz, -m, m);
        deltaMovement = deltaMovement.add(0, dy*0.01, 0);
        this.yRot = Mth.wrapDegrees(this.yRot);

//        if (this.posPointer < 0) {
//            for (int i = 0; i < this.positions.length; ++i) {
//                this.positions[i][0] = this.yRot;
//                this.positions[i][1] = this.getY();
//            }
//        }

        if (++this.posPointer == this.positions.length) {
            this.posPointer = 0;
        }

        this.positions[this.posPointer][0] = this.yRot;
        this.positions[this.posPointer][1] = this.position.y;

        double o = Mth.clamp(Mth.wrapDegrees((double) 180.0F - Mth.atan2(dx, dz) * (double) (180F / (float) Math.PI) - (double) this.yRot), -50.0F, 50.0F);
        Vec3 vec33 = targetLocation.subtract(position.x, position.y, position.z).normalize();
        Vec3 vec34 = (new Vec3(Mth.sin(this.yRot * ((float) Math.PI / 180F)), deltaMovement.y, -Mth.cos(this.yRot * ((float) Math.PI / 180F)))).normalize();
        float p = Math.max(((float) vec34.dot(vec33) + 0.5F) / 1.5F, 0.0F);
        this.yRotA *= 0.8F;
        float f = Mth.sqrt(Entity.getHorizontalDistanceSqr(deltaMovement)) + 1.0F;
        float g = Math.min(f, 40.0F);
        float turnSpeed =  0.7F / g / f;
        this.yRotA = (float) ((double) this.yRotA + o * (double) turnSpeed);
        this.yRot += this.yRotA * 0.1F;
        float q = (float) ((double) 2.0F / (l + (double) 1.0F));
//        float r = 0.06F;
        Vec3 inputVector = getInputVector(new Vec3(0.0F, 0.0F, -1.0F), 0.06F * (p * q + (1.0F - q)), this.yRot);
        deltaMovement = deltaMovement.add(inputVector);
        if (this.inWall) {
            this.move(MoverType.SELF, deltaMovement.scale(0.8F));
        } else {
            this.move(MoverType.SELF, deltaMovement);
        }

        Vec3 vec35 = deltaMovement.normalize();
        double s = 0.8 + 0.15 * (vec35.dot(vec34) + (double) 1.0F) / (double) 2.0F;
        this.deltaMovement = (deltaMovement.multiply(s, 0.91F, s));


//        this.yBodyRot = this.yRot;

        float u = (float) (this.getLatencyPos(5, 1.0F)[1] - this.getLatencyPos(10, 1.0F)[1]) * 10.0F * ((float) Math.PI / 180F);
        float v = Mth.cos(u);
        float w = Mth.sin(u);
        float x = this.yRot * ((float) Math.PI / 180F);
        float y = Mth.sin(x);
        float z = Mth.cos(x);
//        this.tickPart(this.body, (double) (y * 0.5F), (double) 0.0F, (double) (-z * 0.5F));
        this.bodyPos = this.position.add((double) (y * 0.5F), 0.0, (double) (-z * 0.5F));
        float aa = Mth.sin(this.yRot * ((float) Math.PI / 180F) - this.yRotA * 0.01F);
        float ab = Mth.cos(this.yRot * ((float) Math.PI / 180F) - this.yRotA * 0.01F);
        float ac = this.getHeadYOffset();
        this.headPos = this.position.add((double) (aa * 6.5F * v), (double) (ac + w * 6.5F), (double) (-ab * 6.5F * v));
        this.neckPos = this.position.add((aa * 5.5F * v), (double) (ac + w * 5.5F), (double) (-ab * 5.5F * v));

        this.inWall = this.checkWalls(headPos, level, 0.5, 1.0)
                | this.checkWalls(neckPos, level, 1.5, 3.0)
                | this.checkWalls(bodyPos, level, 2.5, 3.0);

        return true;
    }
    public final void move(MoverType moverType, Vec3 vec3) {
//        bb = bb.move(vec3);
//        this.setLocationFromBoundingbox();
        position = position.add(vec3);
    }
//    public void setLocationFromBoundingbox() {
//        this.position = new Vec3((bb.minX + bb.maxX) / (double)2.0F, bb.minY, (bb.minZ + bb.maxZ) / (double)2.0F);
//    }
    private static Vec3 getInputVector(Vec3 vec3, float f, float g) {
        double d = vec3.lengthSqr();
        if (d < 1.0E-7) {
            return Vec3.ZERO;
        } else {
            Vec3 vec32 = (d > (double) 1.0F ? vec3.normalize() : vec3).scale((double) f);
            float h = Mth.sin(g * ((float) Math.PI / 180F));
            float i = Mth.cos(g * ((float) Math.PI / 180F));
            return new Vec3(vec32.x * (double) i - vec32.z * (double) h, vec32.y, vec32.z * (double) i + vec32.x * (double) h);
        }
    }
    public double[] getLatencyPos(int i, float f) {
        f = 1.0F - f;
        int j = this.posPointer - i & 15;
        int k = this.posPointer - i - 1 & 15;
        double[] ds = new double[3];
        double d = this.positions[j][0];
        double e = Mth.wrapDegrees(this.positions[k][0] - d);
        ds[0] = d + e * (double)f;
        d = this.positions[j][1];
        e = this.positions[k][1] - d;
        ds[1] = d + e * (double)f;
        ds[2] = Mth.lerp((double)f, this.positions[j][2], this.positions[k][2]);
        return ds;
    }
    private float getHeadYOffset() {
        double[] ds = this.getLatencyPos(5, 1.0F);
        double[] es = this.getLatencyPos(0, 1.0F);
        return (float)(ds[1] - es[1]);
    }

    boolean checkWalls(Vec3 position, LevelReader level, double halfWidth, double height) {
        int i = Mth.floor(position.x - halfWidth);
        int j = Mth.floor(position.y);
        int k = Mth.floor(position.z - halfWidth);
        int l = Mth.floor(position.x + halfWidth);
        int m = Mth.floor(position.y + height);
        int n = Mth.floor(position.z + halfWidth);
        boolean bl = false;
        for(int o = i; o <= l; ++o) {
            for(int p = j; p <= m; ++p) {
                for(int q = k; q <= n; ++q) {
//                    BlockPos blockPos = new BlockPos(o, p, q);
//                    BlockState blockState = level.getBlockState(blockPos);
//                    Block block = blockState.getBlock();
//                    if (!blockState.isAir() && blockState.getMaterial() != Material.FIRE) {
//                        if (BlockTags.DRAGON_IMMUNE.contains(block)) {
//                            return true;
//                        }
//                    }
                    if (isWall(o,p,q,level))
                        return true;
                }
            }
        }
//        return bl;
        return false;
    }

    private boolean isWall(int x, int y, int z, LevelReader level) {
        long key = (((long) x & 0xFFFFL) << 32) | (((long) y & 0xFFFFL) << 16) | ((long) z & 0xFFFFL);

        if (wallCache.containsKey(key)) {
            return wallCache.get(key);
        }

        // ... compute result
        BlockPos blockPos = new BlockPos(x,y,z);
        BlockState blockState = level.getBlockState(blockPos);
        Block block = blockState.getBlock();

        boolean result = (!blockState.isAir() && blockState.getMaterial() != Material.FIRE && BlockTags.DRAGON_IMMUNE.contains(block))/* wall check logic */;
        wallCache.put(key, result);
        return result;
    }

    public Boolean explode(LevelReader level, double xo, double yo, double zo, float rad) {
        // We care about knockback to the bg hitbox and damage to the dragon head
        // KB
//        double w = Mth.sqrt(entity.distanceToSqr(vec3)) / q;
        float q = rad * 2.0F;
        double d = position.x - xo;
        double e = position.y - yo;
        double f = position.z - zo;
        double w = Mth.sqrt(d*d+e*e+f*f) / q;
        if (w <= 1.0) {
            double x = position.x - xo;
//                    double y = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - this.y;
//            double y = (false ? entity.getY() : entity.getEyeY()) - yo;
            double y = (position.y + 6.8) - yo;
            double z = position.z - zo;
            double aa = Mth.sqrt(x * x + y * y + z * z);
            if (aa != 0.0) {
                x /= aa;
                y /= aa;
                z /= aa;
                double ab = getDragonSeenPercent(xo, yo, zo, level);
                double ac = (1.0 - w) * ab;
//                entity.hurt(this.getDamageSource(), (int)((ac * ac + ac) / 2.0 * 7.0 * q + 1.0));
                double ad = ac;
                System.out.println("State calculated ad:" + ad + " x" + x + " y" + y + " z" + z);
                deltaMovement = deltaMovement.add(x * ad, y * ad, z * ad);
            }
        }
        return (w<=1.0);
    }
    public float explosionDamage(LevelReader level, double xo, double yo, double zo, float rad) {
        // We care about knockback to the bg hitbox and damage to the dragon head
        // KB
//        double w = Mth.sqrt(entity.distanceToSqr(vec3)) / q;
        float q = rad * 2.0F;
        double d = headPos.x - xo;
        double e = headPos.y - yo;
        double f = headPos.z - zo;
        System.out.println("Explosion check: headPos:" + headPos + " explosion pos:" + new Vec3(xo, yo, zo) + " d:" + d + " e:" + e + " f:" + f);
        double w = Mth.sqrt(d*d+e*e+f*f) / q;
        if (w <= 1.0) {
            double x = headPos.x - xo;
//                    double y = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - this.y;
//            double y = (false ? entity.getY() : entity.getEyeY()) - yo;
            double y = (headPos.y + 6.8) - yo;
            double z = headPos.z - zo;
            double aa = Mth.sqrt(x * x + y * y + z * z);
            if (aa != 0.0) {
                double ab = getDragonHeadSeenPercent(xo, yo, zo, level);
                double ac = (1.0 - w) * ab;
                System.out.println("State calculated damage:" + ((ac * ac + ac) / 2.0 * 7.0 * q + 1.0) + " ab:" + ab + " w:" + w);
                return (float) ((ac * ac + ac) / 2.0 * 7.0 * q + 1.0);
            }
        }
        return -1.0F;
    }

    /**
     * Finds all blocking cubes between the dragon and explosion point.
     * Uses cuboid merging to reduce the number of blocks that need to be checked.
     * 
     * @param xo Explosion X coordinate
     * @param yo Explosion Y coordinate
     * @param zo Explosion Z coordinate
     * @param level The level to check
     * @return Set of int[6] arrays representing cuboids {minX, minY, minZ, maxX, maxY, maxZ}
     */
    public ObjectArraySet<int[]> getBlockingCubes(double xo, double yo, double zo, LevelReader level) {
        ObjectArraySet<int[]> blockingCubes = new ObjectArraySet<>();
        
        // Bounding box encompassing dragon and explosion
        int minX = Mth.floor(Math.min(position.x - 8, xo));
        int maxX = Mth.ceil(Math.max(position.x + 8, xo));
        int minY = Mth.floor(Math.min(position.y, yo));
        int maxY = Mth.ceil(Math.max(position.y + 8, yo));
        int minZ = Mth.floor(Math.min(position.z - 8, zo));
        int maxZ = Mth.ceil(Math.max(position.z + 8, zo));
        
        // Track which blocks we've already covered with cubes
        Long2BooleanOpenHashMap coveredCache = new Long2BooleanOpenHashMap(4096);
        
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    long key = encodeBlockPos(x, y, z);
                    
                    // Skip if already covered by a cube
                    if (coveredCache.containsKey(key) && coveredCache.get(key)) {
                        continue;
                    }
                    
                    // Check if this block is blocking (not air, not bedrock)
                    if (isBlockingBlock(x, y, z, level)) {
                        // Find the largest cuboid starting from this position
                        int[] cuboid = findLargestBlockingCuboid(x, y, z, maxX, maxY, maxZ, level, coveredCache);
                        if (cuboid != null) {
                            blockingCubes.add(cuboid);
                            // Mark all blocks in this cuboid as covered
                            markCuboidAsCovered(cuboid, coveredCache);
                        }
                    }
                }
            }
        }
        
        return blockingCubes;
    }
    
    /**
     * Encodes block position to a long key for caching.
     */
    private static long encodeBlockPos(int x, int y, int z) {
        return (((long) x & 0xFFFFL) << 32) | (((long) y & 0xFFFFL) << 16) | ((long) z & 0xFFFFL);
    }
    
    /**
     * Checks if a block is blocking (not air, not bedrock, and dragon-immune).
     */
    private boolean isBlockingBlock(int x, int y, int z, LevelReader level) {
        long key = encodeBlockPos(x, y, z);
        
        if (wallCache.containsKey(key)) {
            return wallCache.get(key);
        }
        
        BlockPos blockPos = new BlockPos(x, y, z);
        BlockState blockState = level.getBlockState(blockPos);
        Block block = blockState.getBlock();
        
        // Block is blocking if it's not air, not fire, and dragon-immune (like bedrock)
        boolean result = !blockState.isAir() && blockState.getMaterial() != Material.FIRE && BlockTags.DRAGON_IMMUNE.contains(block);
        wallCache.put(key, result);
        return result;
    }
    
    /**
     * Finds the largest axis-aligned cuboid of blocking blocks starting from the given position.
     * Uses a greedy approach: expand X first, then Z, then Y.
     */
    private int[] findLargestBlockingCuboid(int startX, int startY, int startZ, 
                                            int maxX, int maxY, int maxZ,
                                            LevelReader level, Long2BooleanOpenHashMap coveredCache) {
        // First pass: find max X extent at starting Y, Z
        int cuboidMaxX = startX;
        for (int x = startX; x <= maxX; x++) {
            if (!isBlockingBlock(x, startY, startZ, level)) {
                break;
            }
            cuboidMaxX = x;
        }
        
        // Second pass: find max Z extent for the X range at starting Y
        int cuboidMaxZ = startZ;
        for (int z = startZ; z <= maxZ; z++) {
            boolean rowBlocked = false;
            for (int x = startX; x <= cuboidMaxX; x++) {
                if (!isBlockingBlock(x, startY, z, level)) {
                    rowBlocked = true;
                    break;
                }
            }
            if (rowBlocked) break;
            cuboidMaxZ = z;
        }
        
        // Third pass: find max Y extent for the X,Z range
        int cuboidMaxY = startY;
        for (int y = startY; y <= maxY; y++) {
            boolean layerBlocked = false;
            for (int x = startX; x <= cuboidMaxX && !layerBlocked; x++) {
                for (int z = startZ; z <= cuboidMaxZ && !layerBlocked; z++) {
                    if (!isBlockingBlock(x, y, z, level)) {
                        layerBlocked = true;
                    }
                }
            }
            if (layerBlocked) break;
            cuboidMaxY = y;
        }
        
        return new int[]{startX, startY, startZ, cuboidMaxX, cuboidMaxY, cuboidMaxZ};
    }
    
    /**
     * Checks if a ray from 'from' to 'to' is blocked by any of the blocking cubes.
     * Much faster than level.clip() as it only checks against pre-computed cubes.
     */
    private boolean isRayBlocked(Vec3 from, Vec3 to, ObjectArraySet<int[]> blockingCubes) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double distance = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        
        if (distance < 0.1) return false;
        
        // Check each blocking cube for intersection
        for (int[] cube : blockingCubes) {
            if (intersectCube(from, to, cube)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Checks if a ray from 'from' to 'to' intersects an axis-aligned cube.
     * Uses the slab method for ray-AABB intersection.
     */
    private boolean intersectCube(Vec3 from, Vec3 to, int[] cube) {
        double minX = cube[0], minY = cube[1], minZ = cube[2];
        double maxX = cube[3] + 1, maxY = cube[4] + 1, maxZ = cube[5] + 1;  // +1 to include the block
        
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        
        double tMin = 0.0;
        double tMax = 1.0;
        
        // X slab
        if (Math.abs(dx) < 1e-8) {
            if (from.x < minX || from.x > maxX) return false;
        } else {
            double tx1 = (minX - from.x) / dx;
            double tx2 = (maxX - from.x) / dx;
            tMin = Math.max(tMin, Math.min(tx1, tx2));
            tMax = Math.min(tMax, Math.max(tx1, tx2));
        }
        
        // Y slab
        if (Math.abs(dy) < 1e-8) {
            if (from.y < minY || from.y > maxY) return false;
        } else {
            double ty1 = (minY - from.y) / dy;
            double ty2 = (maxY - from.y) / dy;
            tMin = Math.max(tMin, Math.min(ty1, ty2));
            tMax = Math.min(tMax, Math.max(ty1, ty2));
        }
        
        // Z slab
        if (Math.abs(dz) < 1e-8) {
            if (from.z < minZ || from.z > maxZ) return false;
        } else {
            double tz1 = (minZ - from.z) / dz;
            double tz2 = (maxZ - from.z) / dz;
            tMin = Math.max(tMin, Math.min(tz1, tz2));
            tMax = Math.min(tMax, Math.max(tz1, tz2));
        }
        
        return tMax >= tMin && tMax >= 0.0;
    }
    
    /**
     * Marks all blocks in a cuboid as covered in the cache.
     */
    private void markCuboidAsCovered(int[] cuboid, Long2BooleanOpenHashMap coveredCache) {
        int minX = cuboid[0], minY = cuboid[1], minZ = cuboid[2];
        int maxX = cuboid[3], maxY = cuboid[4], maxZ = cuboid[5];
        
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    coveredCache.put(encodeBlockPos(x, y, z), true);
                }
            }
        }
    }

    /**
     * Optimized visibility calculation using pre-computed blocking cubes.
     * Uses the slab method for ray-AABB intersection instead of level.clip().
     * Uses fixed 16x8x16 sample grid matching dragon hitbox dimensions (same as GhostExplosion.getSeenPercent).
     */
    public float getDragonSeenPercent(double xo, double yo, double zo, LevelReader level) {
        // Get blocking cubes once, then reuse for all ray checks
        ObjectArraySet<int[]> blockingCubes = getBlockingCubes(xo, yo, zo, level);

        // Fixed sample grid for dragon hitbox (16x8x16) - matches GhostExplosion.getSeenPercent
        int samplesX = 33;
        int samplesY = 17;
        int samplesZ = 33;

        double dragonWidth = 16.0;
        double dragonHeight = 8.0;
        double dragonLength = 16.0;

        int misses = 0;
        int total = (samplesX+1) * (samplesY+1) * (samplesZ+1);

        Vec3 explosionPos = new Vec3(xo, yo, zo);

        for (int ix = 0; ix <= samplesX; ix++) {
            for (int iy = 0; iy <= samplesY; iy++) {
                for (int iz = 0; iz <= samplesZ; iz++) {
                    // Sample points at center of each grid cell - matches GhostExplosion.getSeenPercent
                    double relX = (ix) / (double)samplesX * dragonWidth - dragonWidth / 2.0;
                    double relY = (iy) / (double)samplesY * dragonHeight;
                    double relZ = (iz) / (double)samplesZ * dragonLength - dragonLength / 2.0;
                    if(iy==0 && iz == 0) {
//                        System.out.println("X: " + (relX+position.x));
                    }

                    Vec3 from = position.add(relX, relY, relZ);

                    if (!isRayBlocked(from, explosionPos, blockingCubes)) {
                        misses++;
                    }
                }
            }
        }

        return (float)misses / total;
    }
    public float getDragonHeadSeenPercent(double xo, double yo, double zo, LevelReader level) {
        // Get blocking cubes once, then reuse for all ray checks
        ObjectArraySet<int[]> blockingCubes = getBlockingCubes(xo, yo, zo, level);

        // Fixed sample grid for dragon hitbox (16x8x16) - matches GhostExplosion.getSeenPercent
        int samplesX = 3;
        int samplesY = 3;
        int samplesZ = 3;

        double dragonHeadWidth =  1.0;
        double dragonHeadHeight = 1.0;
        double dragonHeadLength = 1.0;

        int misses = 0;
        int total = (samplesX+1) * (samplesY+1) * (samplesZ+1);

        Vec3 explosionPos = new Vec3(xo, yo, zo);

        for (int ix = 0; ix <= samplesX; ix++) {
            for (int iy = 0; iy <= samplesY; iy++) {
                for (int iz = 0; iz <= samplesZ; iz++) {
                    // Sample points at center of each grid cell - matches GhostExplosion.getSeenPercent
                    double relX = (ix) / (double)samplesX * dragonHeadWidth - dragonHeadWidth / 2.0;
                    double relY = (iy) / (double)samplesY * dragonHeadHeight;
                    double relZ = (iz) / (double)samplesZ * dragonHeadLength - dragonHeadLength / 2.0;
                    if(iy==0 && iz == 0) {
//                        System.out.println("X: " + (relX+position.x));
                    }

                    Vec3 from = headPos.add(relX, relY, relZ);

                    if (!isRayBlocked(from, explosionPos, blockingCubes)) {
                        misses++;
                    }
                }
            }
        }

        return (float)misses / total;
    }
}