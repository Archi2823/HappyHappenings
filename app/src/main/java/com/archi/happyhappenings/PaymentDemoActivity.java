
package com.archi.happyhappenings;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;

public class PaymentDemoActivity extends Activity {

    private static final String TAG = "PaymentDemoActivity";

    private FirebaseFirestore db;

    private String requestId;
    private double totalAmount;
    private double advanceAmount;
    private double remainingAmount;

    private EditText etCardName;
    private EditText etCardNumber;
    private EditText etExpiry;
    private EditText etCvv;

    private Button btnPay;
    private boolean paymentProcessing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();

        requestId = getIntent().getStringExtra("requestId");
        totalAmount = getIntent().getDoubleExtra("totalAmount", 0);
        advanceAmount = getIntent().getDoubleExtra("advanceAmount", 0);
        remainingAmount = getIntent().getDoubleExtra("remainingAmount", 0);

        Log.d(TAG, "Received requestId: " + requestId);
        Log.d(TAG, "Received advanceAmount: " + advanceAmount);

        if (requestId == null || requestId.trim().isEmpty()
                || advanceAmount <= 0) {

            Toast.makeText(
                    this,
                    "Invalid payment details.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        createPaymentScreen();
    }

    private void createPaymentScreen() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(248, 246, 255));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);

        scrollView.addView(root);

        TextView back = new TextView(this);
        back.setText("←  Back");
        back.setTextSize(16);
        back.setTextColor(Color.rgb(90, 80, 100));
        back.setPadding(0, 0, 0, 24);
        back.setOnClickListener(v -> finish());

        root.addView(back);

        TextView title = new TextView(this);
        title.setText("Secure Payment");
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(108, 66, 193));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 8);

        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Happy Happenings • Advance Payment Demo");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.GRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 24);

        root.addView(subtitle);

        // Amount Card
        LinearLayout amountCard = createCard();

        TextView amountTitle = new TextView(this);
        amountTitle.setText("Advance Amount to Pay");
        amountTitle.setTextColor(Color.rgb(90, 70, 120));
        amountTitle.setTextSize(16);
        amountTitle.setGravity(Gravity.CENTER);

        amountCard.addView(amountTitle);

        TextView advanceText = new TextView(this);
        advanceText.setText(formatCurrency(advanceAmount));
        advanceText.setTextSize(32);
        advanceText.setTypeface(null, Typeface.BOLD);
        advanceText.setTextColor(Color.rgb(108, 66, 193));
        advanceText.setGravity(Gravity.CENTER);
        advanceText.setPadding(0, 12, 0, 16);

        amountCard.addView(advanceText);

        addAmountInfo(
                amountCard,
                "Total Event Cost",
                formatCurrency(totalAmount)
        );

        addAmountInfo(
                amountCard,
                "Advance Payable Now",
                formatCurrency(advanceAmount)
        );

        addAmountInfo(
                amountCard,
                "Remaining After Advance",
                formatCurrency(remainingAmount)
        );

        root.addView(amountCard);

        // Payment Details Card
        LinearLayout paymentCard = createCard();

        TextView formHeading = new TextView(this);
        formHeading.setText("Card Details");
        formHeading.setTextSize(20);
        formHeading.setTypeface(null, Typeface.BOLD);
        formHeading.setTextColor(Color.rgb(75, 50, 120));
        formHeading.setPadding(0, 0, 0, 16);

        paymentCard.addView(formHeading);

        etCardName = createInput(
                "Cardholder Name",
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_WORDS
        );

        paymentCard.addView(etCardName);

        etCardNumber = createInput(
                "Card Number (16 digits)",
                InputType.TYPE_CLASS_NUMBER
        );

        paymentCard.addView(etCardNumber);

        etExpiry = createInput(
                "Expiry (MM/YY)",
                InputType.TYPE_CLASS_TEXT
        );

        paymentCard.addView(etExpiry);

        etCvv = createInput(
                "CVV (3 digits)",
                InputType.TYPE_CLASS_NUMBER
        );

        etCvv.setTransformationMethod(
                new PasswordTransformationMethod()
        );

        paymentCard.addView(etCvv);

        root.addView(paymentCard);

        TextView demoNote = new TextView(this);
        demoNote.setText(
                "⚠️ Demo Payment Mode\n"
                        + "Enter the details below to continue."
        );
        demoNote.setTextSize(13);
        demoNote.setTextColor(Color.rgb(170, 100, 30));
        demoNote.setPadding(8, 8, 8, 18);

        root.addView(demoNote);

        // Pay Button
        btnPay = new Button(this);
        btnPay.setText("Pay " + formatCurrency(advanceAmount));
        btnPay.setTextColor(Color.WHITE);
        btnPay.setTextSize(16);
        btnPay.setAllCaps(false);

        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(Color.rgb(108, 66, 193));
        buttonBg.setCornerRadius(24);

        btnPay.setBackground(buttonBg);
        btnPay.setOnClickListener(v -> validateAndPay());

        root.addView(btnPay);

        setContentView(scrollView);
    }

    private LinearLayout createCard() {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(22);

        card.setBackground(bg);
        card.setElevation(4);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);

        return card;
    }

    private EditText createInput(String hint, int inputType) {

        EditText input = new EditText(this);
        input.setHint(hint);
        input.setInputType(inputType);
        input.setTextSize(16);
        input.setSingleLine(true);
        input.setPadding(12, 12, 12, 12);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 12);
        input.setLayoutParams(params);

        return input;
    }

    private void addAmountInfo(
            LinearLayout card,
            String label,
            String value) {

        TextView text = new TextView(this);

        text.setText(label + "\n" + value);
        text.setTextSize(15);
        text.setTextColor(Color.rgb(75, 65, 95));
        text.setPadding(0, 8, 0, 12);

        card.addView(text);
    }

    private void validateAndPay() {

        if (paymentProcessing) return;

        String name = etCardName.getText().toString().trim();

        String cardNumber = etCardNumber.getText()
                .toString()
                .trim()
                .replace(" ", "");

        String expiry = etExpiry.getText().toString().trim();

        String cvv = etCvv.getText().toString().trim();

        if (name.isEmpty()) {
            etCardName.setError("Enter cardholder name");
            etCardName.requestFocus();
            return;
        }

        if (!cardNumber.matches("[0-9]{16}")) {
            etCardNumber.setError("Enter a 16-digit card number");
            etCardNumber.requestFocus();
            return;
        }

        if (!isValidExpiry(expiry)) {
            etExpiry.setError("Enter expiry in MM/YY format");
            etExpiry.requestFocus();
            return;
        }

        if (!cvv.matches("[0-9]{3}")) {
            etCvv.setError("Enter a 3-digit CVV");
            etCvv.requestFocus();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm Payment")
                .setMessage(
                        "Pay " + formatCurrency(advanceAmount)
                                + " as event advance?\n\n"
                                + "Proceed with your demo payment?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton(
                        "Pay Now",
                        (dialog, which) -> processDemoPayment()
                )
                .show();
    }

    private boolean isValidExpiry(String expiry) {

        if (!expiry.matches("^(0[1-9]|1[0-2])/[0-9]{2}$")) {
            return false;
        }

        try {

            String[] parts = expiry.split("/");

            int month = Integer.parseInt(parts[0]);
            int year = 2000 + Integer.parseInt(parts[1]);

            java.util.Calendar now =
                    java.util.Calendar.getInstance();

            int currentYear =
                    now.get(java.util.Calendar.YEAR);

            int currentMonth =
                    now.get(java.util.Calendar.MONTH) + 1;

            return year > currentYear
                    || (year == currentYear && month >= currentMonth);

        } catch (Exception e) {
            return false;
        }
    }

    private void processDemoPayment() {

        if (paymentProcessing) return;

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            paymentFailed("Please login again.");
            return;
        }

        paymentProcessing = true;

        btnPay.setEnabled(false);
        btnPay.setText("Processing...");

        Log.d(TAG, "Reading event request: " + requestId);

        db.collection("eventRequests")
                .document(requestId)
                .get()
                .addOnSuccessListener(document -> {

                    if (!document.exists()) {
                        paymentFailed(
                                "Event request not found. Request ID: " + requestId
                        );
                        return;
                    }

                    String customerUid =
                            document.getString("customerUid");

                    String status =
                            document.getString("status");

                    String paymentStatus =
                            document.getString("paymentStatus");

                    Object advanceObject =
                            document.get("acceptedAdvanceAmount");

                    Object remainingObject =
                            document.get("acceptedRemainingAmount");

                    // Diagnostic logs
                    Log.d(TAG, "Document ID: " + document.getId());
                    Log.d(TAG, "Event status: " + status);
                    Log.d(TAG, "Payment status: " + paymentStatus);
                    Log.d(TAG, "Accepted advance: " + advanceObject);
                    Log.d(TAG, "Accepted remaining: " + remainingObject);

                    if (customerUid == null
                            || !customerUid.equals(currentUser.getUid())) {

                        paymentFailed(
                                "This event request does not belong to your account."
                        );
                        return;
                    }

                    if (!"Accepted".equals(status)) {
                        paymentFailed(
                                "Event request is not accepted. Current status: "
                                        + status
                        );
                        return;
                    }

                    if (paymentStatus == null) {
                        paymentFailed(
                                "Payment status is missing in Firestore. "
                                        + "Please check the accepted event request."
                        );
                        return;
                    }

                    if (!"Pending".equalsIgnoreCase(paymentStatus.trim())) {
                        paymentFailed(
                                "Payment is not pending. Current status: "
                                        + paymentStatus
                        );
                        return;
                    }

                    if (!(advanceObject instanceof Number)
                            || !(remainingObject instanceof Number)) {

                        paymentFailed(
                                "Accepted payment amounts are missing in Firestore."
                        );
                        return;
                    }

                    double storedAdvance =
                            ((Number) advanceObject).doubleValue();

                    double storedRemaining =
                            ((Number) remainingObject).doubleValue();

                    if (storedAdvance <= 0 || storedRemaining < 0) {
                        paymentFailed(
                                "Invalid accepted payment amounts."
                        );
                        return;
                    }

                    if (Math.abs(storedAdvance - advanceAmount) > 0.01) {
                        paymentFailed(
                                "Advance amount mismatch. Please reopen the payment page."
                        );
                        return;
                    }

                    HashMap<String, Object> paymentData =
                            new HashMap<>();

                    paymentData.put("paymentStatus", "Paid");
                    paymentData.put("paymentMode", "Demo");
                    paymentData.put("paymentDemo", true);
                    paymentData.put("paidAmount", storedAdvance);
                    paymentData.put("paidCurrency", "INR");
                    paymentData.put("advanceAmount", storedAdvance);
                    paymentData.put("remainingAmount", storedRemaining);

                    paymentData.put(
                            "paymentPaidAt",
                            FieldValue.serverTimestamp()
                    );

                    db.collection("eventRequests")
                            .document(requestId)
                            .update(paymentData)
                            .addOnSuccessListener(unused -> {

                                advanceAmount = storedAdvance;
                                remainingAmount = storedRemaining;

                                paymentProcessing = false;

                                Log.d(TAG, "Payment status updated to Paid");

                                showPaymentSuccess();
                            })
                            .addOnFailureListener(e -> {

                                Log.e(
                                        TAG,
                                        "Firestore payment update failed",
                                        e
                                );

                                paymentFailed(
                                        "Firestore update failed: "
                                                + e.getMessage()
                                );
                            });
                })
                .addOnFailureListener(e -> {

                    Log.e(
                            TAG,
                            "Could not read event request: " + requestId,
                            e
                    );

                    paymentFailed(
                            "Firestore read failed: " + e.getMessage()
                    );
                });
    }

    private void paymentFailed(String message) {

        paymentProcessing = false;

        if (btnPay != null) {
            btnPay.setEnabled(true);
            btnPay.setText(
                    "Pay " + formatCurrency(advanceAmount)
            );
        }

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    private void showPaymentSuccess() {

        new AlertDialog.Builder(this)
                .setTitle("🎉 Payment Successful!")
                .setMessage(
                        "Demo payment completed successfully.\n\n"
                                + "Advance Paid: "
                                + formatCurrency(advanceAmount)
                                + "\nRemaining Balance: "
                                + formatCurrency(remainingAmount)
                                + "\n\nYour event quotation is accepted."
                )
                .setCancelable(false)
                .setPositiveButton("Done", (dialog, which) -> {
                    setResult(RESULT_OK);
                    finish();
                })
                .show();
    }

    private String formatCurrency(double amount) {

        NumberFormat nf =
                NumberFormat.getNumberInstance(
                        new Locale("en", "IN")
                );

        nf.setMaximumFractionDigits(2);
        nf.setMinimumFractionDigits(0);

        return "₹ " + nf.format(amount);
    }
}
