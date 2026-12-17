package com.morajkar.granthsangrah;
public class ShareProvider extends android.content.ContentProvider {
    private java.io.File fileFor(android.net.Uri u) {
        return new java.io.File(new java.io.File(getContext().getCacheDir(), "share"), new java.io.File(u.getPath()).getName());
    }
    public int delete(android.net.Uri u, String s, String[] a) { return 0; }
    public String getType(android.net.Uri u) { return "image/png"; }
    public android.net.Uri insert(android.net.Uri u, android.content.ContentValues v) { return null; }
    public boolean onCreate() { return true; }
    public android.os.ParcelFileDescriptor openFile(android.net.Uri u, String m) throws java.io.FileNotFoundException {
        return android.os.ParcelFileDescriptor.open(fileFor(u), 268435456);
    }
    public android.database.Cursor query(android.net.Uri u, String[] p, String s, String[] a, String o) {
        java.io.File f = fileFor(u);
        android.database.MatrixCursor c = new android.database.MatrixCursor(new String[]{"_display_name", "_size"});
        c.addRow(new Object[]{f.getName(), Long.valueOf(f.length())});
        return c;
    }
    public int update(android.net.Uri u, android.content.ContentValues v, String s, String[] a) { return 0; }
}
