package de.hsrm.mi.enia.mp3player.business;

public class track{
    String title;
    long length;
    long lengthInMilliseconds;
    String album;
    String interpret;
    String filename;
    byte[] albumImage;


    public track(String title, long length, String album, String interpret, String filename) {
        this(title, length, album, interpret, filename, null);
    }


    public track(String title, long length, String album, String interpret, String filename, byte[] albumImage) {
        this(title, length, album, interpret, filename, albumImage, length * 1000);
    }


    public track(String title, long length, String album, String interpret, String filename, byte[] albumImage,long lengthInMilliseconds) {
        this.title = title;
        this.length = length;
        this.lengthInMilliseconds = lengthInMilliseconds;
        this.album = album;
        this.interpret = interpret;
        this.filename = filename;
        this.albumImage = albumImage;
    }

    public String getTitle() {
        return title;
    }

    public long getLength() {
        return length;
    }

    public long getLengthInMilliseconds() {
        return lengthInMilliseconds;
    }

    public String getAlbum() {
        return album;
    }

    public String getInterpret() {
        return interpret;
    }

    public String getFilename() {
        return filename;
    }

    public byte[] getAlbumImage() {
        return albumImage;
    }

    @Override
    public String toString() {
        String titleText = title == null || title.isBlank() ? "Unbekannter Titel" : title;
        String artistText = interpret == null || interpret.isBlank() ? "Unbekannter Interpret" : interpret;
        return titleText + " - " + artistText;
    }

}