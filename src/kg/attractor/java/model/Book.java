package kg.attractor.java.model;


public class Book {
    private int id;
    private String title;
    private String author;
    private String imageUrl;
    private boolean issued;
    private String issuedToEmployeeId;

    public Book(int id, String title, String author, String imageUrl, boolean issued, String issuedToEmployeeId) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.imageUrl = imageUrl;
        this.issued = issued;
        this.issuedToEmployeeId = issuedToEmployeeId;
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", issued=" + issued +
                ", issuedToEmployeeId='" + issuedToEmployeeId + '\'' +
                '}';
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isIssued() {
        return issued;
    }

    public void setIssued(boolean issued) {
        this.issued = issued;
    }

    public String getIssuedToEmployeeId() {
        return issuedToEmployeeId;
    }

    public void setIssuedToEmployeeId(String issuedToEmployeeId) {
        this.issuedToEmployeeId = issuedToEmployeeId;
    }
}
