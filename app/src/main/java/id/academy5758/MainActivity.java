
package id.academy5758;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(12, 28, 49);
    private final int green = Color.rgb(27, 177, 105);
    private final int pale = Color.rgb(239, 244, 248);
    private DB db;
    private LinearLayout page;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new DB(this);
        dashboard();
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(4, 8, 4, 8);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private void base(String subtitle) {
        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(20, 22, 20, 28);
        page.setBackgroundColor(pale);
        scroll.addView(page);
        setContentView(scroll);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(18, 18, 18, 18);
        header.setBackgroundColor(navy);
        header.addView(label("5758 FOOTBALL ACADEMY", 21, Color.WHITE, true));
        header.addView(label(subtitle, 13, Color.rgb(190, 211, 225), false));
        page.addView(header);
    }

    private void button(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(green));
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 7, 0, 7);
        page.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private void section(String text) {
        page.addView(label(text, 18, navy, true));
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        return e;
    }

    private void dashboard() {
        base("PLAYER DEVELOPMENT SYSTEM • OFFLINE");
        page.addView(label("Selamat datang!", 23, navy, true));
        page.addView(label(
            "Manajemen akademi untuk kelompok usia U-8 sampai U-20.",
            15, Color.DKGRAY, false));

        SQLiteDatabase r = db.getReadableDatabase();
        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setGravity(Gravity.CENTER);
        stats.addView(stat("PEMAIN", count(r, "players")));
        stats.addView(stat("ABSENSI", count(r, "attendance")));
        stats.addView(stat("SCOUTING", count(r, "scouting")));
        page.addView(stats);

        section("MENU AKADEMI");
        button("DATA PEMAIN", this::players);
        button("ABSENSI LATIHAN", this::attendance);
        button("SCOUTING PEMAIN", this::scouting);
        button("TENTANG APLIKASI", this::about);
        page.addView(label(
            "Data tersimpan di perangkat ini. Aplikasi dapat digunakan tanpa internet.",
            12, Color.GRAY, false));
    }

    private android.view.View stat(String title, int value) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(9, 14, 9, 14);
        box.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(3, 10, 3, 16);
        box.setLayoutParams(lp);
        box.addView(label(String.valueOf(value), 22, green, true));
        box.addView(label(title, 10, navy, true));
        return box;
    }

    private int count(SQLiteDatabase r, String table) {
        Cursor c = r.rawQuery("SELECT COUNT(*) FROM " + table, null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    private void players() {
        base("DATA PEMAIN");
        button("TAMBAH PEMAIN", this::addPlayer);
        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT id,name,age_group,position,jersey FROM players ORDER BY name",
            null);

        if (c.getCount() == 0)
            page.addView(label("Belum ada data pemain.", 14, Color.DKGRAY, false));

        while (c.moveToNext()) {
            final int id = c.getInt(0);
            String item = c.getString(1) + " • " + c.getString(2)
                + "\nPosisi: " + c.getString(3)
                + " | No: " + c.getString(4);
            TextView row = label(item, 15, navy, true);
            row.setBackgroundColor(Color.WHITE);
            row.setPadding(14, 14, 14, 14);
            LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(0, 5, 0, 5);
            page.addView(row, lp);
            row.setOnClickListener(v -> playerActions(id));
        }
        c.close();
        button("KEMBALI KE DASHBOARD", this::dashboard);
    }

    private void addPlayer() {
        LinearLayout form = new LinearLayout(this);
        form.setPadding(8, 4, 8, 4);
        form.setOrientation(LinearLayout.VERTICAL);

        EditText name = field("Nama lengkap pemain");
        EditText age = field("Kelompok usia (contoh U-10)");
        EditText position = field("Posisi bermain");
        EditText jersey = field("Nomor punggung");
        EditText dob = field("Tanggal lahir (DD-MM-YYYY)");

        form.addView(name);
        form.addView(age);
        form.addView(position);
        form.addView(jersey);
        form.addView(dob);

        new AlertDialog.Builder(this)
            .setTitle("Tambah Pemain")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", (d, w) -> {
                if (name.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this, "Nama pemain wajib diisi",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                ContentValues v = new ContentValues();
                v.put("name", name.getText().toString().trim());
                v.put("age_group", age.getText().toString().trim());
                v.put("position", position.getText().toString().trim());
                v.put("jersey", jersey.getText().toString().trim());
                v.put("dob", dob.getText().toString().trim());
                db.getWritableDatabase().insert("players", null, v);
                players();
            }).show();
    }

    private void playerActions(int id) {
        new AlertDialog.Builder(this)
            .setTitle("Data Pemain")
            .setItems(new String[]{"Catat Kehadiran", "Buat Scouting"},
                (d, which) -> {
                    if (which == 0) addAttendance(id);
                    else addScouting(id);
                })
            .setNegativeButton("Tutup", null)
            .show();
    }

    private void attendance() {
        base("ABSENSI LATIHAN");
        button("CATAT KEHADIRAN", () -> {
            Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT id,name FROM players ORDER BY name", null);
            if (!c.moveToFirst()) {
                c.close();
                new AlertDialog.Builder(this)
                    .setMessage("Tambahkan data pemain terlebih dahulu.")
                    .setPositiveButton("OK", null).show();
                return;
            }
            String[] names = new String[c.getCount()];
            int[] ids = new int[c.getCount()];
            int i = 0;
            do {
                ids[i] = c.getInt(0);
                names[i] = c.getString(1);
                i++;
            } while (c.moveToNext());
            c.close();

            new AlertDialog.Builder(this)
                .setTitle("Pilih pemain")
                .setItems(names, (d, which) -> addAttendance(ids[which]))
                .show();
        });

        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT p.name,a.status,a.date FROM attendance a " +
            "JOIN players p ON p.id=a.player_id ORDER BY a.id DESC", null);

        while (c.moveToNext())
            page.addView(label(
                c.getString(0) + " • " + c.getString(1)
                + "\n" + c.getString(2), 14, navy, true));

        if (c.getCount() == 0)
            page.addView(label("Belum ada catatan absensi.",
                14, Color.DKGRAY, false));

        c.close();
        button("KEMBALI KE DASHBOARD", this::dashboard);
    }

    private void addAttendance(int playerId) {
        String[] statuses = {"Hadir", "Izin", "Sakit", "Alpa"};
        new AlertDialog.Builder(this)
            .setTitle("Status kehadiran")
            .setItems(statuses, (d, which) -> {
                ContentValues v = new ContentValues();
                v.put("player_id", playerId);
                v.put("status", statuses[which]);
                v.put("date", new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm", Locale.getDefault())
                    .format(new Date()));
                db.getWritableDatabase().insert("attendance", null, v);
                attendance();
            }).show();
    }

    private void scouting() {
        base("SCOUTING PEMAIN");
        button("TAMBAH PENILAIAN", () -> {
            Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT id,name FROM players ORDER BY name", null);
            if (!c.moveToFirst()) {
                c.close();
                new AlertDialog.Builder(this)
                    .setMessage("Tambahkan pemain terlebih dahulu.")
                    .setPositiveButton("OK", null).show();
                return;
            }
            String[] names = new String[c.getCount()];
            int[] ids = new int[c.getCount()];
            int i = 0;
            do {
                ids[i] = c.getInt(0);
                names[i] = c.getString(1);
                i++;
            } while (c.moveToNext());
            c.close();

            new AlertDialog.Builder(this)
                .setTitle("Pilih pemain")
                .setItems(names, (d, which) -> addScouting(ids[which]))
                .show();
        });

        Cursor c = db.getReadableDatabase().rawQuery(
            "SELECT p.name,s.technical,s.tactical,s.physical,s.mental," +
            "s.notes,s.date FROM scouting s " +
            "JOIN players p ON p.id=s.player_id ORDER BY s.id DESC", null);

        while (c.moveToNext()) {
            String item = c.getString(0)
                + "\nTeknik " + c.getInt(1)
                + " • Taktik " + c.getInt(2)
                + " • Fisik " + c.getInt(3)
                + " • Mental " + c.getInt(4)
                + "\n" + c.getString(5)
                + "\n" + c.getString(6);
            TextView row = label(item, 14, navy, false);
            row.setBackgroundColor(Color.WHITE);
            page.addView(row);
        }

        if (c.getCount() == 0)
            page.addView(label("Belum ada laporan scouting.",
                14, Color.DKGRAY, false));

        c.close();
        button("KEMBALI KE DASHBOARD", this::dashboard);
    }

    private void addScouting(int playerId) {
        LinearLayout form = new LinearLayout(this);
        form.setPadding(8, 4, 8, 4);
        form.setOrientation(LinearLayout.VERTICAL);

        EditText technical = field("Teknik (0-100)");
        EditText tactical = field("Taktik (0-100)");
        EditText physical = field("Fisik (0-100)");
        EditText mental = field("Mental (0-100)");
        EditText notes = field("Catatan pelatih");

        form.addView(technical);
        form.addView(tactical);
        form.addView(physical);
        form.addView(mental);
        form.addView(notes);

        new AlertDialog.Builder(this)
            .setTitle("Penilaian Scouting")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", (d, w) -> {
                ContentValues v = new ContentValues();
                v.put("player_id", playerId);
                v.put("technical", score(technical.getText().toString()));
                v.put("tactical", score(tactical.getText().toString()));
                v.put("physical", score(physical.getText().toString()));
                v.put("mental", score(mental.getText().toString()));
                v.put("notes", notes.getText().toString());
                v.put("date", new SimpleDateFormat(
                    "dd-MM-yyyy", Locale.getDefault()).format(new Date()));
                db.getWritableDatabase().insert("scouting", null, v);
                scouting();
            }).show();
    }

    private int score(String s) {
        try {
            return Math.max(0, Math.min(100, Integer.parseInt(s.trim())));
        } catch (Exception e) {
            return 0;
        }
    }

    private void about() {
        base("TENTANG APLIKASI");
        page.addView(label("5758 Football Academy", 22, navy, true));
        page.addView(label(
            "Aplikasi manajemen akademi sepak bola untuk admin dan pelatih. " +
            "Dirancang untuk kelompok usia U-8 hingga U-20. Data pemain, " +
            "absensi, dan scouting disimpan secara lokal pada perangkat.",
            15, Color.DKGRAY, false));
        button("KEMBALI KE DASHBOARD", this::dashboard);
    }

    private static class DB extends SQLiteOpenHelper {
        DB(Context c) {
            super(c, "5758_academy.db", null, 1);
        }

        @Override public void onCreate(SQLiteDatabase d) {
            d.execSQL("CREATE TABLE players (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, age_group TEXT, position TEXT, " +
                "jersey TEXT, dob TEXT)");

            d.execSQL("CREATE TABLE attendance (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "player_id INTEGER, status TEXT, date TEXT)");

            d.execSQL("CREATE TABLE scouting (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "player_id INTEGER, technical INTEGER, tactical INTEGER, " +
                "physical INTEGER, mental INTEGER, notes TEXT, date TEXT)");
        }

        @Override public void onUpgrade(
            SQLiteDatabase d, int oldVersion, int newVersion) { }
    }
}
