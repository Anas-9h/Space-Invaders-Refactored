/** Common movement operations for an alien or a group of aliens. */
interface FormationMember {
    void moveHorizontally(int direction);
    void moveDown(int distance);
    boolean hasReachedGround(int limit);
}
