package com.datnamedoo.www.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntUnaryOperator;

public class SnakeContainer {
    private final int WIDTH;
    private final int HEIGHT;


    private int snakeLength;
    private int headX;
    private int headY;


    // note segments is a circular buffer for the snake
    // segments
    private int[] segmentBuffer;
    private int headIdx;



    public SnakeContainer(int gameWidth, int gameHeight, int initX, int initY, int initLength) {
        WIDTH=gameHeight;
        HEIGHT=gameHeight;
        snakeLength=initLength;
        headX=initX;
        headY=initY;
        segmentBuffer = new int[gameWidth*gameHeight];

        addInitialSegments();

    }

    // all initial segments are added to the left
    // of the head segment
    private void addInitialSegments() {
        int xPos  = headX;
        int yPos = headY;
        headIdx=snakeLength-1;
        // adds initial segments to array
        for (int i = snakeLength-1; i >= 0; i--) {
            segmentBuffer[i]=yPos*WIDTH+xPos;
            xPos-=1;
        }
    }

    // returns an array of all snake segment 
    // positions
    public int[] getSnakeSegments() {
        int[] segments = new int[snakeLength];
        // start at head idx and work backwards
        int idx=headIdx;
        for (int i = 0; i < snakeLength; i ++) {
            // wrap around
            if (idx < 0) idx = segmentBuffer.length-1;
            //add segments
            segments[i]=segmentBuffer[idx];
            idx--;
        }
        return segments;
    }

    // updates the head position of the snake by x and y pos
    public void setNewHead(int x, int y, boolean grow) {
        headX=x;
        headY=y;
        // increment snake length if growing
        if (grow) snakeLength+=1;
        headIdx+=1;
        if (headIdx >= segmentBuffer.length) headIdx=0;
        segmentBuffer[headIdx]=y*WIDTH+x;
    }



    public int getHeadX() {
        return this.headX;
    }
    public int getHeadY() {
        return this.headY;
    }
    public int getSnakeLength() {
        return this.snakeLength;
    }
}
