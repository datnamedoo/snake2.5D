package com.datnamedoo.www.rendering;

import java.util.ArrayList;
import java.util.PriorityQueue;

import com.datnamedoo.www.TileMap;

public class RayData {
    // enum for representing what a ray hits
    public static enum HitType {WALL, ENTITY, OBJECT, NONE}

    // record for holding temp position data
    public static record HitInfo(int x, int y, double initAngle, double angle, double distance, int texureIdx, double texPerc, HitType hitType, int rayNum) {}

    // holds the final collection of hit walls and objects from a full raycast of the current screen
    public static record HitData(ArrayList<HitInfo> walls, PriorityQueue<HitInfo> objects, ArrayList<HitInfo> enemies ) {}

    // a record for holding data required for raycasting
    public static record RaycasterConfig(int x, int y, double angle, TileMap map) {}


}
