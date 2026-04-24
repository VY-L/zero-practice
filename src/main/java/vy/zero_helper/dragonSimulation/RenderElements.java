package vy.zero_helper.dragonSimulation;

import java.util.concurrent.ConcurrentLinkedQueue;

public class RenderElements {
    public volatile long initialTick;
    public ConcurrentLinkedQueue<ArrowHitEvent> arrowHitEvents = new ConcurrentLinkedQueue<>();
    public ConcurrentLinkedQueue<DamageEvent> damageEvents = new ConcurrentLinkedQueue<>();
    public ConcurrentLinkedQueue<KBExplosionEvent> kbExplosionEvents = new ConcurrentLinkedQueue<>();
    public ConcurrentLinkedQueue<Curve> damageCurves = new ConcurrentLinkedQueue<>();
    private FaintNumberHolder damageFainter = new FaintNumberHolder();
    public Curve currentDamageCurve;

    public RenderElements(long initialTick) {
        this.initialTick = initialTick;
    }

    public Curve newDamageCurve(boolean newRotation, long initialTick, int size) {
        if (newRotation) damageFainter = new FaintNumberHolder();
        this.currentDamageCurve = new Curve((int)(initialTick - this.initialTick), size, damageFainter);
        damageCurves.add(this.currentDamageCurve);
        return this.currentDamageCurve;
    }

    public void addArrowHit(long ticks, float deltaHeight, float damage) {
        ArrowHitEvent event = new ArrowHitEvent(ticks, deltaHeight, damage);
        arrowHitEvents.add(event);
    }

    public void addDamageEvent(long ticks, float damage) {
        DamageEvent event = new DamageEvent(ticks, damage);
        damageEvents.add(event);
    }

    public void addKBBed(long tick, float nextRotH, float damage) {
        KBExplosionEvent event = new KBExplosionEvent(tick, nextRotH, damage);
        kbExplosionEvents.add(event);
    }

    public class Curve {
        public int initialTick;
        public int finalTick;
        private int faintingLevel;
        private FaintNumberHolder fh;
        public float[] values;
        public Curve(int tick, int size, FaintNumberHolder fh) {
            this.initialTick = tick;
            this.finalTick = tick;
            this.values = new float[size];
            faintingLevel = ++fh.faintNumber;
            this.fh = fh;
        }
        public Curve(int tick, FaintNumberHolder fh) {
            this.initialTick = tick;
            this.finalTick = tick;
            this.values = new float[70];
            faintingLevel = ++fh.faintNumber;
            this.fh = fh;
        }
        public int getFaintLevel(){return fh.faintNumber - faintingLevel;}
    }
    public static class FaintNumberHolder {
        int faintNumber = 0;
    }


    public class ArrowHitEvent{
        public int tick;
        public float deltaHeight;
        public float damage;
        public ArrowHitEvent(long tick, float deltaHeight, float damage) {
            this.tick = (int)(tick - initialTick);
            this.deltaHeight = deltaHeight;
            this.damage = damage;
        }
    }
    public class DamageEvent{
        public int tick;
        public float damage;
        public DamageEvent(long tick, float damage) {
            this.tick = (int)(tick - initialTick);
            this.damage = damage;
        }
    }
    public class KBExplosionEvent{
        public int tick;
        public float damage;
        public float nextRotH;
        public KBExplosionEvent(long tick, float nextRotH, float damage) {
            this.tick = (int)(tick - initialTick);
            this.nextRotH = nextRotH;
            this.damage = damage;
        }
    }

}
