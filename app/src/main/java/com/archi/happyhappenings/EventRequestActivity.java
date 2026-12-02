package com.archi.happyhappenings;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.Calendar;

public class EventRequestActivity extends Activity {
    private EditText etEventName, etLocation, etGuestCount, etRequirements, etBudget;
    private TextView tvDate;
    private Button btnDate;
    private String eventDate = "";
    private String vendorUid, vendorName, serviceId, serviceName, serviceDescription, category;
    private double servicePrice;
    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vendorUid = getIntent().getStringExtra("vendorUid");
        vendorName = getIntent().getStringExtra("vendorName");
        serviceId = getIntent().getStringExtra("serviceId");
        serviceName = getIntent().getStringExtra("serviceName");
        serviceDescription = getIntent().getStringExtra("serviceDescription");
        category = getIntent().getStringExtra("category");
        servicePrice = getIntent().getDoubleExtra("servicePrice", 0);
        db = FirebaseFirestore.getInstance();
        createScreen();
    }


    private void createScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(248, 246, 255));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);

        TextView back = new TextView(this);
        back.setText("←  Back");
        back.setTextSize(16);
        back.setTextColor(Color.rgb(90, 80, 100));
        back.setPadding(0, 0, 0, 18);
        back.setOnClickListener(v -> finish());
        root.addView(back);

        TextView heading = new TextView(this);
        heading.setText("Send Event Request");
        heading.setTextSize(25);
        heading.setTextColor(Color.rgb(108, 66, 193));
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, 0, 0, 18);
        root.addView(heading);

        TextView vendor = new TextView(this);
        vendor.setText("Vendor: " + (vendorName == null ? "Vendor" : vendorName));
        vendor.setTextSize(18);
        vendor.setTextColor(Color.rgb(50, 40, 70));
        vendor.setTypeface(null, Typeface.BOLD);
        root.addView(vendor);

        TextView selectedService = new TextView(this);
        selectedService.setText("Selected service: " + (serviceName == null ? category : serviceName) + "\nCategory: " + category + "\nService listed price: ₹" + servicePrice);
        selectedService.setTextSize(15);
        selectedService.setTextColor(Color.rgb(108, 66, 193));
        selectedService.setPadding(0, 10, 0, 22);
        root.addView(selectedService);

        etEventName = addInput(root, "Event name (required)", false);
        etLocation = addInput(root, "Event location (optional)", false);
        etGuestCount = addInput(root, "Number of guests (required)", true);

        tvDate = new TextView(this);
        tvDate.setText("Event date: Not selected");
        tvDate.setTextSize(16);
        tvDate.setTextColor(Color.rgb(70, 60, 85));
        tvDate.setPadding(0, 14, 0, 8);
        root.addView(tvDate);

        btnDate = new Button(this);
        btnDate.setText("Choose Event Date");
        btnDate.setAllCaps(false);
        btnDate.setOnClickListener(v -> showDatePicker());
        root.addView(btnDate);

        etRequirements = addInput(root, "Event details and requirements (required)", false);
        etBudget = addInput(root, "Estimated budget (optional, ₹)", true);

        Button submit = new Button(this);
        submit.setText("Send Event Request");
        submit.setAllCaps(false);
        submit.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(108, 66, 193));
        bg.setCornerRadius(18);
        submit.setBackground(bg);
        submit.setPadding(10, 14, 10, 14);
        LinearLayout.LayoutParams submitParams = new LinearLayout.LayoutParams(-1, -2);
        submitParams.setMargins(0, 24, 0, 10);
        submit.setLayoutParams(submitParams);
        submit.setOnClickListener(v -> submitRequest());
        root.addView(submit);

        scroll.addView(root);
        setContentView(scroll);
    }


    private EditText addInput(LinearLayout parent, String hint, boolean numeric) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextSize(16);
        input.setSingleLine(!hint.toLowerCase().contains("requirements") && !hint.toLowerCase().contains("details"));
        if (numeric) {
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        } else if (hint.toLowerCase().contains("requirements") || hint.toLowerCase().contains("details")) {
            input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            input.setMinLines(3);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 8, 0, 8);
        input.setLayoutParams(params);
        parent.addView(input);
        return input;
    }


    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    eventDate = String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                    tvDate.setText("Event date: " + eventDate);
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }


    private void submitRequest() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please login again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String eventName = etEventName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String guestsText = etGuestCount.getText().toString().trim();
        String requirements = etRequirements.getText().toString().trim();
        String budgetText = etBudget.getText().toString().trim();

        if (eventName.isEmpty() || guestsText.isEmpty() || requirements.isEmpty() || eventDate.isEmpty()) {
            Toast.makeText(this, "Please fill event name, date, guest count and requirements.", Toast.LENGTH_LONG).show();
            return;
        }

        int guestCount;
        try {
            guestCount = Integer.parseInt(guestsText);
            if (guestCount < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etGuestCount.setError("Enter a valid guest count");
            return;
        }

        Double budget = null;
        if (!budgetText.isEmpty()) {
            try {
                budget = Double.parseDouble(budgetText);
                if (budget < 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                etBudget.setError("Enter a valid budget");
                return;
            }
        }

        ArrayList<String> requiredServices = new ArrayList<>();
        if (serviceName != null && !serviceName.trim().isEmpty()) {
            requiredServices.add(serviceName);
        }
        if (category != null && !category.trim().isEmpty() && !requiredServices.contains(category)) {
            requiredServices.add(category);
        }

        java.util.HashMap<String, Object> request = new java.util.HashMap<>();
        request.put("customerUid", user.getUid());
        request.put("customerEmail", user.getEmail() == null ? "" : user.getEmail());
        request.put("vendorUid", vendorUid);
        request.put("vendorName", vendorName == null ? "Vendor" : vendorName);
        request.put("eventName", eventName);
        request.put("eventDate", eventDate);
        request.put("eventLocation", location);
        request.put("guestCount", guestCount);
        request.put("requiredServices", requiredServices);
        request.put("requirements", requirements);
        if (budget != null) request.put("budget", budget);
        request.put("status", "RequestSent");
        request.put("negotiationUsed", false);
        request.put("negotiationCount", 0);
        request.put("createdAt", FieldValue.serverTimestamp());

        db.collection("eventRequests").add(request)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Event request sent to vendor!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Unable to send request: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
