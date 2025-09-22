package rs.raf.vebdomaci6.responses;

public class ReactionTotals {
    private int likes;
    private int dislikes;

    public ReactionTotals() { }

    public ReactionTotals(int likes, int dislikes) {
        this.likes = likes;
        this.dislikes = dislikes;
    }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public int getDislikes() { return dislikes; }
    public void setDislikes(int dislikes) { this.dislikes = dislikes; }
}
