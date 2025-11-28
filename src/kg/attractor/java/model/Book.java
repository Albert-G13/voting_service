package kg.attractor.java.model;


public class Book {
    private int id;
    private String title;
    private String author;
    private String imageUrl;
    private boolean issued;
    private Integer issuedToEmployeeId;

    public Book(int id, String title, String author, String imageUrl, boolean issued, int issuedToEmployeeId) {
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


    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isIssued() {
        return issued;
    }

    public int getIssuedToEmployeeId() {
        return issuedToEmployeeId;
    }
}
