package vy.zero_helper;

public class ZeroHelperConfig {
    public int tickSize = 2; //pixels per tick
    public int forwardsTicks = 30;
    public int backwardsTicks = 80;
    public int originX = 10;
    public int originY = 10;
    public int HAxisOffset = 50;
    public int graphHeight = 100;
    public int thickness = 1;
    public int frameColor = 0xFFFFFFFF;
    public int horizontalAxisColor = 0xFFFFFFFF;
    public int verticalAxisColor = 0xFFFFFFFF;
    public int graphWidth() {return tickSize * (forwardsTicks + backwardsTicks);}
    public int nonBedDamageLineColor = 0x60FF9999;
    public int nonBedDamageCooldownColor = 0x20FF9999;
    public int getVerticalAxisX() {return originX + (backwardsTicks) * tickSize;}
    public int KBBedColor = 0xF0FF0000;
    public int nonKBBedColor = 0xF0CE8D68;
    public int damageColor = 0xFFFFFF00;
    public int damageColor1Faint = 0x60FFFF00;
    public int damageColorFaint = 0x30FFFF00;
}
