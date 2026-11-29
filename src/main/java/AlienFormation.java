import java.util.List;

/** Moves its members together using the same operations as a single alien. */
class AlienFormation implements FormationMember {
    private final List<? extends FormationMember> members;

    AlienFormation(List<? extends FormationMember> members) {
        this.members = members;
    }

    @Override
    public void moveHorizontally(int direction) {
        for (FormationMember member : members) {
            member.moveHorizontally(direction);
        }
    }

    @Override
    public void moveDown(int distance) {
        for (FormationMember member : members) {
            member.moveDown(distance);
        }
    }
    @Override
    public boolean hasReachedGround(int limit) {
        for (FormationMember member : members) {
            if (member.hasReachedGround(limit)) {
                return true;
            }
        }
        return false;
    }
}
