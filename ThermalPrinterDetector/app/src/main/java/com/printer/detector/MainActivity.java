package com.printer.detector;

import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.text.format.Formatter;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private TextView textViewStatus;
    private ListView listViewPrinters;
    private Button btnScan, btnPrintTest;
    private List<String> printerIps = new ArrayList<>();
    private String selectedIp = null;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewStatus = findViewById(R.id.textViewStatus);
        listViewPrinters = findViewById(R.id.listViewPrinters);
        btnScan = findViewById(R.id.btnScan);
        btnPrintTest = findViewById(R.id.btnPrintTest);

        adapter = new ArrayAdapter<String>(this, R.layout.printer_item, R.id.textViewIp, printerIps) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                // Personalizar se selecionado
                String ip = getItem(position);
                if (ip != null && ip.equals(selectedIp)) {
                    view.setBackgroundResource(R.drawable.item_background_selected);
                } else {
                    view.setBackgroundResource(R.drawable.item_background);
                }
                return view;
            }
        };
        listViewPrinters.setAdapter(adapter);

        listViewPrinters.setOnItemClickListener((parent, view, position, id) -> {
            selectedIp = printerIps.get(position);
            btnPrintTest.setEnabled(true);
            adapter.notifyDataSetChanged();
            textViewStatus.setText("Selecionado: " + selectedIp);
        });

        btnScan.setOnClickListener(v -> startScanning());

        btnPrintTest.setOnClickListener(v -> testPrint());
    }

    private void startScanning() {
        printerIps.clear();
        adapter.notifyDataSetChanged();
        selectedIp = null;
        btnPrintTest.setEnabled(false);
        btnScan.setEnabled(false);
        textViewStatus.setText("Status: Buscando...");

        new Thread(() -> {
            try {
                String localIp = getLocalIpAddress();
                if (localIp == null || localIp.contains("0.0.0.0")) {
                    updateStatus("Erro: Wi-Fi não conectado");
                    enableScanButton();
                    return;
                }

                String subnet = localIp.substring(0, localIp.lastIndexOf(".") + 1);
                ExecutorService executor = Executors.newFixedThreadPool(30);

                for (int i = 1; i <= 254; i++) {
                    final String ip = subnet + i;
                    executor.execute(() -> {
                        if (isPortOpen(ip, 9100, 250)) {
                            runOnUiThread(() -> {
                                printerIps.add(ip);
                                adapter.notifyDataSetChanged();
                                textViewStatus.setText("Encontrado: " + printerIps.size() + " dispositivos");
                            });
                        }
                    });
                }

                executor.shutdown();
                executor.awaitTermination(30, TimeUnit.SECONDS);

                updateStatus(printerIps.isEmpty() ? "Status: Nenhuma impressora encontrada" : "Status: Busca finalizada");
            } catch (Exception e) {
                updateStatus("Erro no escaneamento: " + e.getMessage());
            } finally {
                enableScanButton();
            }
        }).start();
    }

    private boolean isPortOpen(String ip, int port, int timeout) {
        try {
            Socket socket = new Socket();
            socket.setTcpNoDelay(true);
            socket.setSoLinger(true, 0);
            socket.connect(new InetSocketAddress(ip, port), timeout);
            socket.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void testPrint() {
        if (selectedIp == null) return;

        new Thread(() -> {
            try {
                updateStatus("Status: Enviando impressão...");
                Socket socket = new Socket();
                socket.connect(new InetSocketAddress(selectedIp, 9100), 2000);
                OutputStream os = socket.getOutputStream();

                String testMsg = "\n*** TESTE DE IMPRESSAO ***\n" +
                               "Sistema Restaurante\n" +
                               "Mesa 1\n" +
                               "Data: " + new java.util.Date() + "\n\n\n\n\n";

                os.write(testMsg.getBytes("CP850")); // CP850 para caracteres latinos comuns em impressoras térmicas
                os.flush();
                os.close();
                socket.close();

                runOnUiThread(() -> Toast.makeText(this, "Teste enviado com sucesso!", Toast.LENGTH_SHORT).show());
                updateStatus("Status: Impressão enviada!");
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Falha na impressão: " + e.getMessage(), Toast.LENGTH_LONG).show());
                updateStatus("Status: Falha ao imprimir");
            }
        }).start();
    }

    private String getLocalIpAddress() {
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        WifiInfo wifiInfo = wm.getConnectionInfo();
        return Formatter.formatIpAddress(wifiInfo.getIpAddress());
    }

    private void updateStatus(final String status) {
        runOnUiThread(() -> textViewStatus.setText(status));
    }

    private void enableScanButton() {
        runOnUiThread(() -> btnScan.setEnabled(true));
    }
}
