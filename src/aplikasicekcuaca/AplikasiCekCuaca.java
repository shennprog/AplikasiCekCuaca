package aplikasicekcuaca;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import org.json.*;

public class AplikasiCekCuaca extends JFrame {
    private JTextField txtKota;
    private JTextArea txtHasil;
    private JButton btnCekCuaca;
    private JLabel lblIkon; // untuk ikon cuaca

    public AplikasiCekCuaca() {
        setTitle("Aplikasi Cek Cuaca Sederhana");
        setSize(400, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        add(new JLabel("Masukkan Nama Kota:"));
        txtKota = new JTextField(20);
        add(txtKota);

        btnCekCuaca = new JButton("Cek Cuaca");
        add(btnCekCuaca);

        lblIkon = new JLabel("☀️"); // default ikon
        lblIkon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        add(lblIkon);

        txtHasil = new JTextArea(10, 30);
        txtHasil.setEditable(false);
        add(new JScrollPane(txtHasil));

        btnCekCuaca.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cekCuaca();
            }
        });
    }

    private void cekCuaca() {
        String kota = txtKota.getText().trim();

        if (kota.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nama kota!");
            return;
        }

        try {
            JSONObject dataCuaca = getWeather(kota);

            String namaKota = dataCuaca.getString("name");
            JSONObject main = dataCuaca.getJSONObject("main");
            JSONArray weatherArray = dataCuaca.getJSONArray("weather");
            JSONObject weather = weatherArray.getJSONObject(0);
            JSONObject wind = dataCuaca.getJSONObject("wind");

            double suhu = main.getDouble("temp");
            int kelembapan = main.getInt("humidity");
            double kecepatanAngin = wind.getDouble("speed");
            String kondisi = weather.getString("description");

            // Tentukan ikon berdasarkan kondisi
            String ikon = tentukanIkon(kondisi);
            lblIkon.setText(ikon);

            // Tampilkan hasil
            txtHasil.setText(
                "Kota: " + namaKota + "\n" +
                "Suhu: " + suhu + " °C\n" +
                "Kondisi: " + kondisi + "\n" +
                "Kelembapan: " + kelembapan + "%\n" +
                "Kecepatan Angin: " + kecepatanAngin + " m/s"
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data cuaca: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private JSONObject getWeather(String city) throws Exception {
        String API_KEY = "95ae8418a2481cb8872eb3f54a71090d"; // API key kamu

        // 1️⃣ Ambil koordinat kota
        String geoUrl = "https://api.openweathermap.org/geo/1.0/direct?q=" + URLEncoder.encode(city, "UTF-8")
                + "&limit=1&appid=" + API_KEY;

        String geoResponse = getHttpResponse(geoUrl);
        JSONArray geoData = new JSONArray(geoResponse);

        if (geoData.length() == 0) {
            throw new Exception("Kota tidak ditemukan: " + city);
        }

        double lat = geoData.getJSONObject(0).getDouble("lat");
        double lon = geoData.getJSONObject(0).getDouble("lon");

        // 2️⃣ Ambil data cuaca dari API 2.5
        String weatherUrl = "https://api.openweathermap.org/data/2.5/weather?lat=" + lat
                + "&lon=" + lon
                + "&units=metric&appid=" + API_KEY;

        String weatherResponse = getHttpResponse(weatherUrl);
        return new JSONObject(weatherResponse);
    }

    private String getHttpResponse(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        if (conn.getResponseCode() != 200) {
            throw new Exception("Server returned HTTP response code: " + conn.getResponseCode() + " for URL: " + urlString);
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder result = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            result.append(line);
        }

        reader.close();
        return result.toString();
    }

    private String tentukanIkon(String kondisi) {
        kondisi = kondisi.toLowerCase();
        if (kondisi.contains("rain")) return "🌧️";
        if (kondisi.contains("cloud")) return "☁️";
        if (kondisi.contains("thunder")) return "⛈️";
        if (kondisi.contains("snow")) return "❄️";
        if (kondisi.contains("clear")) return "☀️";
        if (kondisi.contains("mist") || kondisi.contains("fog")) return "🌫️";
        return "🌈"; // default
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AplikasiCekCuaca().setVisible(true);
        });
    }
}
