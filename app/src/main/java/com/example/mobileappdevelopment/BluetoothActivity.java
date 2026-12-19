package com.example.mobileappdevelopment;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Set;

public class BluetoothActivity extends AppCompatActivity {

    private LinearLayout btnTurnOn, btnTurnOff, btnGetVisible, btnListDevices;
    private TextView tvBluetoothStatus;
    private ListView lvPairedDevices;
    private ListView lvAvailableDevices;
    private ProgressBar progressScan;

    private BluetoothAdapter bluetoothAdapter;
    private ArrayAdapter<String> pairedDeviceAdapter;
    private ArrayAdapter<String> availableDeviceAdapter;
    private ArrayList<String> availableDeviceList = new ArrayList<>();
    private ArrayList<BluetoothDevice> availableDeviceObjects = new ArrayList<>();

    private ActivityResultLauncher<String[]> permissionLauncher;
    private ActivityResultLauncher<Intent> enableBluetoothLauncher;

    private boolean isScanning = false;
    private Handler scanHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupBluetooth();
        setupLaunchers();
        setupClickListeners();
        updateBluetoothStatus();

        IntentFilter filter = new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(bluetoothStateReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(bluetoothStateReceiver, filter);
        }

        IntentFilter discoveryFilter = new IntentFilter();
        discoveryFilter.addAction(BluetoothDevice.ACTION_FOUND);
        discoveryFilter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        registerReceiver(discoveryReceiver, discoveryFilter);

        loadPairedDevices();
    }

    private void initViews() {
        btnTurnOn = findViewById(R.id.btnTurnOn);
        btnTurnOff = findViewById(R.id.btnTurnOff);
        btnGetVisible = findViewById(R.id.btnGetVisible);
        btnListDevices = findViewById(R.id.btnListDevices);
        tvBluetoothStatus = findViewById(R.id.tvBluetoothStatus);
        lvPairedDevices = findViewById(R.id.lvPairedDevices);
        lvAvailableDevices = findViewById(R.id.lvAvailableDevices);
        progressScan = findViewById(R.id.progressScan);

        pairedDeviceAdapter = new ArrayAdapter<String>(this, R.layout.bluetooth_device_item, R.id.tvDeviceName, new ArrayList<String>());
        lvPairedDevices.setAdapter(pairedDeviceAdapter);

        availableDeviceAdapter = new ArrayAdapter<String>(this, R.layout.bluetooth_device_item, R.id.tvDeviceName, availableDeviceList);
        lvAvailableDevices.setAdapter(availableDeviceAdapter);

        lvAvailableDevices.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position < availableDeviceObjects.size()) {
                    BluetoothDevice device = availableDeviceObjects.get(position);
                    if (device != null) {
                        pairDevice(device);
                    }
                }
            }
        });
    }

    private void setupBluetooth() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported on this device", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupLaunchers() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    boolean allGranted = true;
                    for (Boolean granted : result.values()) {
                        if (!granted) {
                            allGranted = false;
                            break;
                        }
                    }
                    if (allGranted) {
                        Toast.makeText(this, "Bluetooth permissions granted", Toast.LENGTH_SHORT).show();
                        if (bluetoothAdapter != null && !bluetoothAdapter.isEnabled()) {
                            Intent turnOnIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                            enableBluetoothLauncher.launch(turnOnIntent);
                        }
                    } else {
                        Toast.makeText(this, "Bluetooth permissions required", Toast.LENGTH_LONG).show();
                    }
                }
        );

        enableBluetoothLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Toast.makeText(this, "Bluetooth turned on", Toast.LENGTH_SHORT).show();
                        updateBluetoothStatus();
                        loadPairedDevices();
                    } else {
                        Toast.makeText(this, "Bluetooth enable cancelled", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void setupClickListeners() {
        btnTurnOn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkPermissions()) {
                    turnOnBluetooth();
                }
            }
        });

        btnTurnOff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkPermissions()) {
                    turnOffBluetooth();
                }
            }
        });

        btnGetVisible.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkDiscoverablePermissions()) {
                    makeDiscoverable();
                }
            }
        });

        btnListDevices.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkPermissions()) {
                    startDeviceDiscovery();
                }
            }
        });
    }

    private void startDeviceDiscovery() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Toast.makeText(this, "Please turn on Bluetooth first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isScanning) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
                bluetoothAdapter.cancelDiscovery();
            }
            return;
        }

        availableDeviceList.clear();
        availableDeviceObjects.clear();
        availableDeviceAdapter.notifyDataSetChanged();
        progressScan.setVisibility(View.VISIBLE);
        isScanning = true;
        btnListDevices.setEnabled(false);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Bluetooth scan permission required", Toast.LENGTH_SHORT).show();
            return;
        }

        bluetoothAdapter.startDiscovery();
        Toast.makeText(this, "Scanning for devices...", Toast.LENGTH_SHORT).show();

        scanHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isScanning) {
                    stopDiscovery();
                }
            }
        }, 30000);
    }

    private void stopDiscovery() {
        if (bluetoothAdapter != null) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
                bluetoothAdapter.cancelDiscovery();
            }
        }
        isScanning = false;
        btnListDevices.setEnabled(true);
        progressScan.setVisibility(View.GONE);
    }

    private final BroadcastReceiver discoveryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();

            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                if (ActivityCompat.checkSelfPermission(BluetoothActivity.this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && device.getName() != null && !device.getName().isEmpty()) {
                    boolean exists = false;
                    for (BluetoothDevice d : availableDeviceObjects) {
                        if (d.getAddress().equals(device.getAddress())) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        String deviceInfo = device.getName() + "\n" + device.getAddress();
                        availableDeviceList.add(deviceInfo);
                        availableDeviceObjects.add(device);
                        availableDeviceAdapter.notifyDataSetChanged();
                    }
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                stopDiscovery();
                if (availableDeviceList.isEmpty()) {
                    availableDeviceList.add("No devices found");
                    availableDeviceAdapter.notifyDataSetChanged();
                }
                Toast.makeText(BluetoothActivity.this, "Scan complete. Found " + availableDeviceList.size() + " device(s)", Toast.LENGTH_SHORT).show();
            }
        }
    };

    private void pairDevice(BluetoothDevice device) {
        if (device == null) return;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Bluetooth connect permission required", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            if (device.getBondState() == BluetoothDevice.BOND_BONDED) {
                Toast.makeText(this, "Already paired with " + device.getName(), Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(this)
                    .setTitle("Pair Device")
                    .setMessage("Do you want to pair with " + device.getName() + "?")
                    .setPositiveButton("Pair", new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            try {
                                if (ActivityCompat.checkSelfPermission(BluetoothActivity.this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                                    boolean success = device.createBond();
                                    if (success) {
                                        Toast.makeText(BluetoothActivity.this, "Pairing initiated with " + device.getName(), Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(BluetoothActivity.this, "Failed to initiate pairing", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            } catch (SecurityException e) {
                                Toast.makeText(BluetoothActivity.this, "Pairing failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            } catch (Exception e) {
                                Toast.makeText(BluetoothActivity.this, "Pairing failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPairedDevices() {
        pairedDeviceAdapter.clear();

        if (bluetoothAdapter == null) {
            pairedDeviceAdapter.notifyDataSetChanged();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            pairedDeviceAdapter.add("Bluetooth is OFF");
            pairedDeviceAdapter.notifyDataSetChanged();
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            pairedDeviceAdapter.add("Permission required");
            pairedDeviceAdapter.notifyDataSetChanged();
            return;
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();

        if (!pairedDevices.isEmpty()) {
            for (BluetoothDevice device : pairedDevices) {
                String deviceName = device.getName() != null ? device.getName() : "Unknown";
                String deviceAddress = device.getAddress();
                pairedDeviceAdapter.add(deviceName + "\n" + deviceAddress);
            }
            Toast.makeText(this, "Found " + pairedDevices.size() + " paired devices", Toast.LENGTH_SHORT).show();
        } else {
            pairedDeviceAdapter.add("No paired devices");
        }

        pairedDeviceAdapter.notifyDataSetChanged();
    }

    private boolean checkPermissions() {
        if (bluetoothAdapter == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            boolean hasConnect = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
            boolean hasScan = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
            boolean hasLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

            if (!hasConnect || !hasScan || !hasLocation) {
                String[] perms = {
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.ACCESS_FINE_LOCATION
                };
                permissionLauncher.launch(perms);
                return false;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                String[] perms = {
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                };
                permissionLauncher.launch(perms);
                return false;
            }
        }
        return true;
    }

    private boolean checkDiscoverablePermissions() {
        if (bluetoothAdapter == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            boolean hasConnect = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
            boolean hasScan = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
            boolean hasAdvertise = ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED;
            boolean hasLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

            if (!hasConnect || !hasScan || !hasAdvertise || !hasLocation) {
                String[] perms = {
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.BLUETOOTH_ADVERTISE,
                        Manifest.permission.ACCESS_FINE_LOCATION
                };
                permissionLauncher.launch(perms);
                return false;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                String[] perms = {
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                };
                permissionLauncher.launch(perms);
                return false;
            }
        }
        return true;
    }

    private void turnOnBluetooth() {
        if (bluetoothAdapter == null) return;

        try {
            if (!bluetoothAdapter.isEnabled()) {
                Intent turnOnIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                enableBluetoothLauncher.launch(turnOnIntent);
            } else {
                Toast.makeText(this, "Bluetooth is already on", Toast.LENGTH_SHORT).show();
                updateBluetoothStatus();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied for Bluetooth operation", Toast.LENGTH_SHORT).show();
        }
    }

    private void turnOffBluetooth() {
        if (bluetoothAdapter == null) return;

        try {
            if (bluetoothAdapter.isEnabled()) {
                boolean success = bluetoothAdapter.disable();
                if (success) {
                    Toast.makeText(this, "Turning Bluetooth off...", Toast.LENGTH_SHORT).show();
                    updateBluetoothStatus();
                    loadPairedDevices();
                } else {
                    Toast.makeText(this, "Please turn off Bluetooth from system settings", Toast.LENGTH_LONG).show();
                    Intent settingsIntent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
                    startActivity(settingsIntent);
                }
            } else {
                Toast.makeText(this, "Bluetooth is already off", Toast.LENGTH_SHORT).show();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied for Bluetooth operation", Toast.LENGTH_SHORT).show();
        }
    }

    private void makeDiscoverable() {
        if (bluetoothAdapter == null) return;

        try {
            if (!bluetoothAdapter.isEnabled()) {
                Toast.makeText(this, "Please turn on Bluetooth first", Toast.LENGTH_SHORT).show();
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.BLUETOOTH_ADVERTISE},
                            200);
                    return;
                }
            }

            Intent discoverableIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE);
            discoverableIntent.putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120);
            startActivity(discoverableIntent);
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied for discoverable mode", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBluetoothStatus() {
        if (bluetoothAdapter == null) return;

        if (bluetoothAdapter.isEnabled()) {
            tvBluetoothStatus.setText("Bluetooth: ON");
            tvBluetoothStatus.setTextColor(getColor(android.R.color.holo_green_light));
        } else {
            tvBluetoothStatus.setText("Bluetooth: OFF");
            tvBluetoothStatus.setTextColor(getColor(android.R.color.holo_red_light));
        }
    }

    private final BroadcastReceiver bluetoothStateReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            final String action = intent.getAction();
            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                switch (state) {
                    case BluetoothAdapter.STATE_ON:
                        Toast.makeText(BluetoothActivity.this, "Bluetooth is ON", Toast.LENGTH_SHORT).show();
                        updateBluetoothStatus();
                        loadPairedDevices();
                        break;
                    case BluetoothAdapter.STATE_OFF:
                        Toast.makeText(BluetoothActivity.this, "Bluetooth is OFF", Toast.LENGTH_SHORT).show();
                        updateBluetoothStatus();
                        availableDeviceList.clear();
                        availableDeviceObjects.clear();
                        availableDeviceAdapter.notifyDataSetChanged();
                        loadPairedDevices();
                        break;
                    default:
                        break;
                }
            }
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(bluetoothStateReceiver);
            unregisterReceiver(discoveryReceiver);
        } catch (Exception e) {
            // Ignore
        }
        if (bluetoothAdapter != null && isScanning) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
                bluetoothAdapter.cancelDiscovery();
            }
        }
        scanHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 200) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "BLUETOOTH_ADVERTISE granted!", Toast.LENGTH_SHORT).show();
                makeDiscoverable();
            } else {
                Toast.makeText(this, "BLUETOOTH_ADVERTISE permission required for discoverable mode", Toast.LENGTH_LONG).show();
            }
            return;
        }

        boolean allGranted = true;
        for (int grantResult : grantResults) {
            if (grantResult != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (allGranted) {
            Toast.makeText(this, "Permissions granted!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Permissions required for Bluetooth features", Toast.LENGTH_LONG).show();
        }
    }
}