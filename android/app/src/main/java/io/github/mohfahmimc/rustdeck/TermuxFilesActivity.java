package io.github.mohfahmimc.rustdeck;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import android.widget.*;
import java.io.*;
import java.util.*;

public class TermuxFilesActivity extends Activity {
    private final Deque<String> path = new ArrayDeque<>();
    private Uri tree;
    private ListView list;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        list = new ListView(this);
        list.setFitsSystemWindows(true);
        setContentView(list);
        String saved = getPreferences(MODE_PRIVATE).getString("tree", null);
        if (saved != null) open(Uri.parse(saved));
        else {
            Toast.makeText(this, "Tap Use this folder",
                    Toast.LENGTH_LONG).show();
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).putExtra(
                    DocumentsContract.EXTRA_INITIAL_URI, DocumentsContract.buildDocumentUri(
                    "com.termux.documents", "/data/data/com.termux/files/home")), 1);
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (result != RESULT_OK || data == null
                || !"com.termux.documents".equals(data.getData().getAuthority())) {
            Toast.makeText(this, "Please choose Termux", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        getContentResolver().takePersistableUriPermission(data.getData(),
                Intent.FLAG_GRANT_READ_URI_PERMISSION);
        getPreferences(MODE_PRIVATE).edit().putString("tree", data.getData().toString()).apply();
        open(data.getData());
    }

    private void open(Uri uri) {
        tree = uri;
        path.push(DocumentsContract.getTreeDocumentId(uri));
        show();
    }

    private void show() {
        List<String[]> items = new ArrayList<>();
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, path.peek());
        String[] columns = {Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME,
                Document.COLUMN_MIME_TYPE};
        try (Cursor c = getContentResolver().query(children, columns, null, null, null)) {
            while (c != null && c.moveToNext()) {
                items.add(new String[]{c.getString(0), c.getString(1), c.getString(2)});
            }
        } catch (Exception e) {
            Toast.makeText(this, "Cannot read Termux: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        items.sort((a, b) -> a[1].compareToIgnoreCase(b[1]));
        List<String> names = new ArrayList<>();
        for (String[] i : items) {
            names.add(Document.MIME_TYPE_DIR.equals(i[2]) ? i[1] + "/" : i[1]);
        }
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        list.setOnItemClickListener((p, v, n, id) -> {
            String[] i = items.get(n);
            if (Document.MIME_TYPE_DIR.equals(i[2])) {
                path.push(i[0]);
                show();
            } else read(i[0], i[1]);
        });
    }

    private void read(String id, String name) {
        Uri file = DocumentsContract.buildDocumentUriUsingTree(tree, id);
        try (InputStream in = getContentResolver().openInputStream(file)) {
            byte[] buf = new byte[100000];
            int total = 0, n;
            while (total < buf.length && (n = in.read(buf, total, buf.length - total)) > 0) total += n;
            TextView text = new TextView(this);
            text.setText(new String(buf, 0, total, "UTF-8"));
            text.setTextIsSelectable(true);
            text.setPadding(32, 32, 32, 32);
            ScrollView scroll = new ScrollView(this);
            scroll.addView(text);
            new AlertDialog.Builder(this).setTitle(name).setView(scroll)
                    .setPositiveButton("Close", null).show();
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open file", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (path.size() > 1) {
            path.pop();
            show();
        } else super.onBackPressed();
    }
}
