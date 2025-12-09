package kg.attractor.java.model;

public class Candidate {
    private int candidateId;
    private String name;
    private String photo;
    private int voteCount;
    private int percent;

    public Candidate(int candidateId, String name, String photo, int voteCount, int percent) {
        this.candidateId = candidateId;
        this.name = name;
        this.photo = photo;
        this.voteCount = voteCount;
        this.percent = percent;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(int voteCount) {
        this.voteCount = voteCount;
    }
}
