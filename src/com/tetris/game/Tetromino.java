package com.tetris.game;
import com.tetris.util.TetrisColors;
import java.awt.Color;

public class Tetromino {
    public enum Type {I,O,T,S,Z,J,L}

    private static final int[][][][] SHAPES = {
            //I
            {
                    {{0,0,0,0},{1,1,1,1},{0,0,0,0},{0,0,0,0}},
                    {{0,0,1,0},{0,0,1,0},{0,0,1,0},{0,0,1,0}},
                    {{0,0,0,0},{0,0,0,0},{1,1,1,1},{0,0,0,0}},
                    {{0,1,0,0},{0,1,0,0},{0,1,0,0},{0,1,0,0}}
            },
            //O
            {
                    {{0,1,1,0},{0,1,1,0},{0,0,0,0},{0,0,0,0}},
                    {{0,1,1,0},{0,1,1,0},{0,0,0,0},{0,0,0,0}},
                    {{0,1,1,0},{0,1,1,0},{0,0,0,0},{0,0,0,0}},
                    {{0,1,1,0},{0,1,1,0},{0,0,0,0},{0,0,0,0}}
            },
            //T
            {
                    {{0,1,0,0},{1,1,1,0},{0,0,0,0},{0,0,0,0}},
                    {{0,1,0,0},{0,1,1,0},{0,1,0,0},{0,0,0,0}},
                    {{0,0,0,0},{1,1,1,0},{0,1,0,0},{0,0,0,0}},
                    {{0,1,0,0},{1,1,0,0},{0,1,0,0},{0,0,0,0}}
            },
            //S
            {
                    {{0,1,1,0},{1,1,0,0},{0,0,0,0},{0,0,0,0}},
                    {{0,1,0,0},{0,1,1,0},{0,1,0,0},{0,0,0,0}},
                    {{0,0,0,0},{0,1,1,0},{1,1,0,0},{0,0,0,0}},
                    {{1,0,0,0},{1,1,0,0},{0,1,0,0},{0,0,0,0}}
            },
            //Z
            {
                    {{1,1,0,0},{0,1,1,0},{0,0,0,0},{0,0,0,0}},
                    {{0,0,1,0},{0,1,1,0},{0,0,1,0},{0,0,0,0}},
                    {{0,0,0,0},{1,1,0,0},{0,1,1,0},{0,0,0,0}},
                    {{0,1,0,0},{1,1,0,0},{0,1,0,0},{0,0,0,0}}
            },
            //J
            {
                    {{1,0,0,0},{1,1,1,0},{0,0,0,0},{0,0,0,0}},
                    {{0,1,1,0},{0,1,0,0},{0,1,0,0},{0,0,0,0}},
                    {{0,0,0,0},{1,1,1,0},{0,0,1,0},{0,0,0,0}},
                    {{0,1,0,0},{0,1,0,0},{1,1,0,0},{0,0,0,0}}
            },
            //L
            {
                    {{0,0,1,0},{1,1,1,0},{0,0,0,0},{0,0,0,0}},
                    {{0,1,0,0},{0,1,0,0},{0,1,1,0},{0,0,0,0}},
                    {{0,0,0,0},{1,1,1,0},{1,0,0,0},{0,0,0,0}},
                    {{1,1,0,0},{0,1,0,0},{0,1,0,0},{0,0,0,0}}
            },
    };

    private static final Color[] COLORS = TetrisColors.Piece_Colors;

    private Type type;
    private int rotation;
    private int x,y;

    public Tetromino (Type type){
        this.type = type;
        this.rotation = 0;
        this.x = 3;
        this.y = 0;
    }

    public static Tetromino random(){
        Type[] types = Type.values();
        return new Tetromino(types[(int)(Math.random() * types.length)]);
    }

    public int [][] getShape(){
        return SHAPES[type.ordinal()][rotation];
    }

    public void rotateRight(){
        rotation = (rotation + 1) % 4;
    }

    public void rotateLeft(){
        rotation = (rotation + 3) % 4;
    }

    public Color getColor(){
        return COLORS[type.ordinal()];
    }

    public Type getType() {
        return type;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getRotation() {
        return rotation;
    }

    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    public Tetromino copy(){
        Tetromino t = new Tetromino(type);
        t.rotation = rotation;
        t.x = x;
        t.y = y;
        return t;
    }
}
