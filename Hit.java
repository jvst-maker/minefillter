package pl.example.chatfilter;

/** Klikalny prostokąt z akcją. */
record Hit(int x, int y, int w, int h, Runnable action) {
    boolean contains(double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
