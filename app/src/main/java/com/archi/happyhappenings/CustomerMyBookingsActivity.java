
package com.archi.happyhappenings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CustomerMyBookingsActivity extends Activity {

    private static final int PAYMENT_DEMO_REQUEST = 501;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private LinearLayout eventRequestsContainer;
    private LinearLayout bookingsContainer;
    private TextView tvEventRequestsLoading;
    private TextView tvLoading;

    private Spinner spinnerCategory;
    private Spinner spinnerVendor;
    private Spinner spinnerMonth;
    private Spinner spinnerStatus;

    private Button btnDateFilter;
    private Button btnClearFilters;
    private TextView tvFilterInfo;

    private List<DocumentSnapshot> allBookings = new ArrayList<>();
    private List<DocumentSnapshot> allEventRequests = new ArrayList<>();

    private String selectedCategory = "All Categories";
    private String selectedVendor = "All Vendors";
    private String selectedMonth = "All Months";
    private String selectedStatus = "All Status";
    private String selectedDate = "";

    private boolean suppressFilterCallbacks = false;

    private final String[] monthNames = {
            "All Months", "January", "February", "March", "April",
            "May", "June", "July", "August", "September",
            "October", "November", "December"
    };

    private final String[] statusNames = {
            "All Status", "Pending", "Accepted", "Rejected"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        createScreen();
        loadEventRequests();
        loadBookings();
    }

    private void createScreen() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(248, 246, 255));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);

        TextView tvBack = new TextView(this);
        tvBack.setText("←  Back");
        tvBack.setTextSize(16);
        tvBack.setTextColor(Color.rgb(90, 80, 100));
        tvBack.setPadding(0, 8, 0, 20);
        tvBack.setOnClickListener(v -> finish());
        root.addView(tvBack);

        TextView title = new TextView(this);
        title.setText("Happy Happenings");
        title.setTextSize(25);
        title.setTextColor(Color.rgb(108, 66, 193));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 20);
        root.addView(title);

        TextView requestHeading = new TextView(this);
        requestHeading.setText("My Event Requests");
        requestHeading.setTextSize(24);
        requestHeading.setTextColor(Color.rgb(45, 35, 65));
        requestHeading.setTypeface(null, Typeface.BOLD);
        requestHeading.setPadding(0, 0, 0, 8);
        root.addView(requestHeading);

        TextView requestSubtitle = new TextView(this);
        requestSubtitle.setText("Review vendor quotations and manage your event requests");
        requestSubtitle.setTextSize(15);
        requestSubtitle.setTextColor(Color.GRAY);
        requestSubtitle.setPadding(0, 0, 0, 18);
        root.addView(requestSubtitle);

        tvEventRequestsLoading = new TextView(this);
        tvEventRequestsLoading.setText("Loading event requests...");
        tvEventRequestsLoading.setTextSize(15);
        tvEventRequestsLoading.setTextColor(Color.GRAY);
        tvEventRequestsLoading.setGravity(Gravity.CENTER);
        tvEventRequestsLoading.setPadding(0, 16, 0, 18);
        root.addView(tvEventRequestsLoading);

        eventRequestsContainer = new LinearLayout(this);
        eventRequestsContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(eventRequestsContainer);

        TextView bookingsHeading = new TextView(this);
        bookingsHeading.setText("My Confirmed / Existing Bookings");
        bookingsHeading.setTextSize(23);
        bookingsHeading.setTextColor(Color.rgb(45, 35, 65));
        bookingsHeading.setTypeface(null, Typeface.BOLD);
        bookingsHeading.setPadding(0, 24, 0, 8);
        root.addView(bookingsHeading);

        TextView bookingsSubtitle = new TextView(this);
        bookingsSubtitle.setText("Track and filter your service bookings");
        bookingsSubtitle.setTextSize(15);
        bookingsSubtitle.setTextColor(Color.GRAY);
        bookingsSubtitle.setPadding(0, 0, 0, 22);
        root.addView(bookingsSubtitle);

        createFilterSection(root);

        tvLoading = new TextView(this);
        tvLoading.setText("Loading bookings...");
        tvLoading.setTextSize(16);
        tvLoading.setTextColor(Color.GRAY);
        tvLoading.setGravity(Gravity.CENTER);
        tvLoading.setPadding(0, 30, 0, 30);
        root.addView(tvLoading);

        bookingsContainer = new LinearLayout(this);
        bookingsContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(bookingsContainer);

        scrollView.addView(root);
        setContentView(scrollView);
    }

    private void createFilterSection(LinearLayout root) {
        LinearLayout filterBox = new LinearLayout(this);
        filterBox.setOrientation(LinearLayout.VERTICAL);
        filterBox.setPadding(16, 16, 16, 16);

        GradientDrawable filterBg = new GradientDrawable();
        filterBg.setColor(Color.WHITE);
        filterBg.setCornerRadius(20);
        filterBox.setBackground(filterBg);
        filterBox.setElevation(3);

        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        boxParams.setMargins(0, 0, 0, 20);
        filterBox.setLayoutParams(boxParams);

        TextView filterHeading = new TextView(this);
        filterHeading.setText("🔎  Filter Bookings");
        filterHeading.setTextSize(18);
        filterHeading.setTypeface(null, Typeface.BOLD);
        filterHeading.setTextColor(Color.rgb(75, 50, 120));
        filterHeading.setPadding(0, 0, 0, 14);
        filterBox.addView(filterHeading);

        filterBox.addView(createFilterLabel("Month"));
        spinnerMonth = new Spinner(this);
        filterBox.addView(spinnerMonth);

        TextView statusLabel = createFilterLabel("Booking Status");
        statusLabel.setPadding(0, 14, 0, 6);
        filterBox.addView(statusLabel);

        spinnerStatus = new Spinner(this);
        filterBox.addView(spinnerStatus);

        TextView categoryLabel = createFilterLabel("Category");
        categoryLabel.setPadding(0, 14, 0, 6);
        filterBox.addView(categoryLabel);

        spinnerCategory = new Spinner(this);
        filterBox.addView(spinnerCategory);

        TextView vendorLabel = createFilterLabel("Vendor");
        vendorLabel.setPadding(0, 14, 0, 6);
        filterBox.addView(vendorLabel);

        spinnerVendor = new Spinner(this);
        filterBox.addView(spinnerVendor);

        TextView dateLabel = createFilterLabel("Event Date");
        dateLabel.setPadding(0, 14, 0, 6);
        filterBox.addView(dateLabel);

        btnDateFilter = new Button(this);
        btnDateFilter.setText("📅  Select Event Date");
        btnDateFilter.setTextColor(Color.rgb(90, 60, 140));
        btnDateFilter.setAllCaps(false);
        btnDateFilter.setOnClickListener(v -> openDatePicker());
        filterBox.addView(btnDateFilter);

        btnClearFilters = new Button(this);
        btnClearFilters.setText("✖  Clear All Filters");
        btnClearFilters.setTextColor(Color.rgb(110, 75, 140));
        btnClearFilters.setAllCaps(false);
        btnClearFilters.setOnClickListener(v -> clearFilters());

        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        clearParams.setMargins(0, 8, 0, 0);
        btnClearFilters.setLayoutParams(clearParams);
        filterBox.addView(btnClearFilters);

        tvFilterInfo = new TextView(this);
        tvFilterInfo.setText("Showing all bookings");
        tvFilterInfo.setTextSize(13);
        tvFilterInfo.setTextColor(Color.GRAY);
        tvFilterInfo.setPadding(0, 12, 0, 0);
        filterBox.addView(tvFilterInfo);

        root.addView(filterBox);
    }

    private TextView createFilterLabel(String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(14);
        label.setTypeface(null, Typeface.BOLD);
        label.setTextColor(Color.rgb(75, 65, 95));
        label.setPadding(0, 0, 0, 6);
        return label;
    }

    private void loadEventRequests() {
        String customerUid = auth.getCurrentUser().getUid();

        db.collection("eventRequests")
                .whereEqualTo("customerUid", customerUid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    tvEventRequestsLoading.setVisibility(View.GONE);
                    allEventRequests.clear();
                    allEventRequests.addAll(querySnapshot.getDocuments());
                    eventRequestsContainer.removeAllViews();

                    if (allEventRequests.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No event requests yet. Send an event request to a vendor to get started.");
                        empty.setTextSize(15);
                        empty.setTextColor(Color.rgb(100, 85, 120));
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(16, 20, 16, 24);
                        eventRequestsContainer.addView(empty);
                        return;
                    }

                    for (DocumentSnapshot document : allEventRequests) {
                        addEventRequestCard(document);
                    }
                })
                .addOnFailureListener(e -> {
                    tvEventRequestsLoading.setText("Unable to load event requests.");
                    tvEventRequestsLoading.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Event requests error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void addEventRequestCard(DocumentSnapshot document) {

        String eventName = getStringValue(document, "eventName", "Event");
        String vendorName = getstringValue(document, "vendorName", "Vendor");
        String eventDate = getstringValue(document, "eventDate", "Not specified");
        String eventLocation = getstringValue(document, "eventLocation", "Not specified");
        String guestCount = getstringValue(document, "guestCount", "Not specified");
        String requirements = getstringValue(document, "requirements", "No event details provided");
        String services = getstringValue(document, "requiredServices", "Not specified");
        String status = getstringValue(document, "status", "RequestSent");

        String quoteMessage = getstringValue(document, "quoteMessage", "");
        String quoteServices = getstringValue(document, "quoteServices", "");
        String quoteSetup = getstringValue(document, "quoteSetupDetails", "");

        String finalQuoteMessage = getstringValue(document, "finalQuoteMessage", "");
        String finalServices = getstringValue(document, "finalQuoteServices", "");
        String finalSetup = getstringValue(document, "finalQuoteSetupDetails", "");

        String negotiationMessage = getstringValue(document, "negotiationMessage", "");
        String negotiationBudget = getstringValue(document, "negotiationBudget", "");

        Double quotePrice = getNumber(document, "quotePrice");
        Double quoteAdvancePercent = getNumber(document, "quoteAdvancePercent");
        Double finalQuotePrice = getNumber(document, "finalQuotePrice");
        Double finalAdvancePercent = getNumber(document, "finalAdvancePercent");
        Double budget = getNumber(document, "budget");

        LinearLayout card = createCardContainer();

        card.addView(createCardTitle("🎉  " + eventName));
        addStatusPill(card, status);

        addInfo(card, "Vendor", vendorName);
        addInfo(card, "Event Date", eventDate);
        addInfo(card, "Location", eventLocation);
        addInfo(card, "Guest Count", guestCount);
        addInfo(card, "Your Requirements", requirements);
        addInfo(card, "Required Services", services);

        if (budget != null) {
            addInfo(card, "Your Budget", formatCurrency(budget));
        }

        if (status.equals("QuoteSent") && quotePrice != null) {

            addQuoteSection(card, "Vendor Quotation", quotePrice,
                    quoteAdvancePercent, quoteServices, quoteSetup, quoteMessage);

            Button negotiateButton = createActionButton(
                    "Request One-Time Negotiation", Color.rgb(225, 157, 43));

            negotiateButton.setOnClickListener(v -> showNegotiationDialog(document));
            card.addView(negotiateButton);

            Button acceptButton = createActionButton(
                    "Accept Quotation", Color.rgb(45, 145, 75));

            acceptButton.setOnClickListener(v ->
                    confirmEventRequestDecision(document, "Accepted"));
            card.addView(acceptButton);

            Button rejectButton = createActionButton(
                    "Reject Quotation", Color.rgb(195, 55, 55));

            rejectButton.setOnClickListener(v ->
                    confirmEventRequestDecision(document, "Rejected"));
            card.addView(rejectButton);
        }

        if (status.equals("NegotiationRequested")) {

            addInfo(card, "Your Negotiation Budget",
                    negotiationBudget.isEmpty()
                            ? "Not provided"
                            : formatCurrencyString(negotiationBudget));

            addInfo(card, "Your Negotiation Message",
                    negotiationMessage.isEmpty() ? "No message" : negotiationMessage);

            TextView waiting = createSmallInfoText(
                    "Waiting for vendor's final quotation after your one-time negotiation request.");

            card.addView(waiting);
        }

        if (status.equals("FinalQuoteSent") && finalQuotePrice != null) {

            addQuoteSection(card, "Final Vendor Quotation", finalQuotePrice,
                    finalAdvancePercent, finalServices, finalSetup, finalQuoteMessage);

            TextView finalNote = createSmallInfoText(
                    "This is the final quotation. Negotiation is no longer available.");

            card.addView(finalNote);

            Button acceptButton = createActionButton(
                    "Accept Final Quotation", Color.rgb(45, 145, 75));

            acceptButton.setOnClickListener(v ->
                    confirmEventRequestDecision(document, "Accepted"));
            card.addView(acceptButton);

            Button rejectButton = createActionButton(
                    "Reject Final Quotation", Color.rgb(195, 55, 55));

            rejectButton.setOnClickListener(v ->
                    confirmEventRequestDecision(document, "Rejected"));
            card.addView(rejectButton);
        }

        if (status.equals("RequestSent")) {

            card.addView(createSmallInfoText(
                    "Your event request has been sent. Waiting for vendor quotation."));

        } else if (status.equals("Accepted")) {

            String acceptedQuoteType = getstringValue(
                    document, "acceptedQuoteType", "InitialQuote");

            Double acceptedPrice = getNumber(document, "acceptedPrice");
            Double acceptedPercent = getNumber(document, "acceptedAdvancePercent");
            Double acceptedAdvance = getNumber(document, "acceptedAdvanceAmount");
            Double acceptedRemaining = getNumber(document, "acceptedRemainingAmount");

            if (acceptedPrice == null) {
                acceptedPrice = acceptedQuoteType.equalsIgnoreCase("FinalQuote")
                        ? finalQuotePrice : quotePrice;
            }

            if (acceptedPercent == null) {
                acceptedPercent = acceptedQuoteType.equalsIgnoreCase("FinalQuote")
                        ? finalAdvancePercent : quoteAdvancePercent;
            }

            if (acceptedAdvance == null && acceptedPrice != null
                    && acceptedPercent != null) {

                acceptedAdvance = acceptedPrice * acceptedPercent / 100.0;
            }

            if (acceptedRemaining == null && acceptedPrice != null
                    && acceptedAdvance != null) {

                acceptedRemaining = acceptedPrice - acceptedAdvance;
            }

            // IMPORTANT: Do not assume Pending when the field is missing.
            String paymentStatus = getstringValue(
                    document, "paymentStatus", "Not Set"
            );

            if (paymentStatus.equalsIgnoreCase("Pending")) {

                card.addView(createSmallInfoText(
                        "You accepted the quotation. Your advance payment is pending."));

            } else if (paymentStatus.equalsIgnoreCase("Paid")) {

                TextView paidInfo = createSmallInfoText(
                        "✓ Advance payment completed successfully.");

                paidInfo.setTextColor(Color.rgb(35, 140, 70));
                card.addView(paidInfo);

            } else {

                TextView missingPaymentInfo = createSmallInfoText(
                        "Payment status is not set in your booking. "
                                + "Please contact support or update the payment status in Firestore.");

                missingPaymentInfo.setTextColor(Color.rgb(190, 100, 30));
                card.addView(missingPaymentInfo);
            }

            if (acceptedPrice != null) {
                addInfo(card, "Accepted Total", formatCurrency(acceptedPrice));
            }

            if (acceptedPercent != null) {
                addInfo(card, "Advance Percentage", acceptedPercent + "%");
            }

            if (acceptedAdvance != null) {
                addInfo(card, "Advance Payment", formatCurrency(acceptedAdvance));
            }

            if (acceptedRemaining != null) {
                addInfo(card, "Remaining Amount", formatCurrency(acceptedRemaining));
            }

            addInfo(card, "Payment Status", paymentStatus);

            // Show payment button ONLY if Firestore explicitly says Pending.
            if (paymentStatus.equalsIgnoreCase("Pending")) {

                Button payAdvanceButton = createActionButton(
                        "Pay Advance Now", Color.rgb(108, 66, 193));

                Double finalAcceptedPrice = acceptedPrice;
                Double finalAcceptedAdvance = acceptedAdvance;
                Double finalAcceptedRemaining = acceptedRemaining;

                payAdvanceButton.setOnClickListener(v -> {

                    if (finalAcceptedPrice != null
                            && finalAcceptedAdvance != null
                            && finalAcceptedRemaining != null
                            && finalAcceptedPrice > 0
                            && finalAcceptedAdvance > 0
                            && finalAcceptedRemaining >= 0) {

                        startPaymentDemo(
                                document.getId(),
                                finalAcceptedPrice,
                                finalAcceptedAdvance,
                                finalAcceptedRemaining
                        );

                    } else {

                        Toast.makeText(this,
                                "Payment details unavailable. Please check the accepted quotation.",
                                Toast.LENGTH_LONG).show();
                    }
                });

                card.addView(payAdvanceButton);
            }
        } else if (status.equals("Rejected")) {

            card.addView(createSmallInfoText("You rejected this quotation."));
        }

        eventRequestsContainer.addView(card);
    }

    private void addQuoteSection(LinearLayout card, String heading, double price,
                                 Double advancePercent, String includedServices,
                                 String setupDetails, String message) {

        TextView quoteHeading = new TextView(this);
        quoteHeading.setText(heading);
        quoteHeading.setTextSize(18);
        quoteHeading.setTypeface(null, Typeface.BOLD);
        quoteHeading.setTextColor(Color.rgb(108, 66, 193));
        quoteHeading.setPadding(0, 14, 0, 10);
        card.addView(quoteHeading);

        addInfo(card, "Estimated Total", formatCurrency(price));

        addInfo(card, "Advance Payment Percentage",
                advancePercent == null ? "Not provided" : advancePercent + "%");

        if (advancePercent != null && advancePercent >= 0 && advancePercent <= 100) {

            double advanceAmount = price * advancePercent / 100.0;
            double remainingAmount = price - advanceAmount;

            addInfo(card, "Advance Amount", formatCurrency(advanceAmount));
            addInfo(card, "Remaining Amount", formatCurrency(remainingAmount));
        }

        addInfo(card, "Included Services",
                includedServices.isEmpty() ? "Not specified" : includedServices);

        addInfo(card, "Setup / Sets Details",
                setupDetails.isEmpty() ? "Not specified" : setupDetails);

        if (!message.isEmpty()) {
            addInfo(card, "Vendor Message", message);
        }
    }

    private void showNegotiationDialog(DocumentSnapshot document) {

        Long negotiationCount = document.getLong("negotiationCount");

        if (Boolean.TRUE.equals(document.getBoolean("negotiationUsed"))
                || (negotiationCount != null && negotiationCount >= 1)) {

            Toast.makeText(this, "Negotiation can only be requested once.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(24, 8, 24, 4);

        EditText budgetInput = new EditText(this);
        budgetInput.setHint("Your counter budget (₹)");
        budgetInput.setInputType(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        content.addView(budgetInput);

        EditText messageInput = new EditText(this);
        messageInput.setHint("Explain what you'd like to change");
        messageInput.setMinLines(3);
        messageInput.setGravity(Gravity.TOP | Gravity.START);
        messageInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);

        LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);

        messageParams.setMargins(0, 12, 0, 0);
        messageInput.setLayoutParams(messageParams);
        content.addView(messageInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("One-Time Negotiation")
                .setMessage("You can request a negotiation only once for this event. "
                        + "After the vendor sends the final quote, you can accept or reject it.")
                .setView(content)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Send Request", null)
                .create();

        dialog.setOnShowListener(d -> {

            Button sendButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            sendButton.setOnClickListener(v -> {

                String budgetText = budgetInput.getText().toString().trim();
                String message = messageInput.getText().toString().trim();

                if (budgetText.isEmpty() || message.isEmpty()) {
                    Toast.makeText(this,
                            "Enter your budget and negotiation message.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                try {

                    double requestedBudget = Double.parseDouble(budgetText);

                    if (requestedBudget <= 0) {
                        Toast.makeText(this, "Budget must be greater than zero.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    sendNegotiationRequest(document, requestedBudget, message);
                    dialog.dismiss();

                } catch (NumberFormatException e) {

                    Toast.makeText(this, "Enter a valid budget.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void sendNegotiationRequest(DocumentSnapshot document,
                                        double budget, String message) {

        String requestId = document.getId();

        db.collection("eventRequests")
                .document(requestId)
                .update(
                        "status", "NegotiationRequested",
                        "negotiationUsed", true,
                        "negotiationCount", 1,
                        "negotiationBudget", budget,
                        "negotiationMessage", message,
                        "negotiationAt", FieldValue.serverTimestamp()
                )
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this, "Negotiation request sent.",
                            Toast.LENGTH_SHORT).show();

                    loadEventRequests();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed to send negotiation: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
    }

    private void confirmEventRequestDecision(DocumentSnapshot document, String decision) {

        String status = getstringValue(document, "status", "");

        boolean isFinalQuote = status.equals("FinalQuoteSent");

        String priceField = isFinalQuote ? "finalQuotePrice" : "quotePrice";
        String percentField = isFinalQuote ? "finalAdvancePercent" : "quoteAdvancePercent";

        Double price = getNumber(document, priceField);
        Double advancePercent = getNumber(document, percentField);

        if (decision.equals("Accepted")) {

            if (price == null || price <= 0) {
                Toast.makeText(this, "Invalid quotation amount.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (advancePercent == null || advancePercent < 0 || advancePercent > 100) {
                Toast.makeText(this, "Invalid advance payment percentage.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String timestampField = isFinalQuote ? "finalDecisionAt" : "decisionAt";

        String message;

        if (decision.equals("Accepted")) {

            double advanceAmount = price * advancePercent / 100.0;
            double remainingAmount = price - advanceAmount;

            message = "Quotation Total: " + formatCurrency(price)
                    + "\n\nAdvance (" + advancePercent + "%): "
                    + formatCurrency(advanceAmount)
                    + "\nRemaining Amount: " + formatCurrency(remainingAmount)
                    + "\n\nPayment is not processed yet. You will proceed to advance payment next.";

        } else {

            message = "Are you sure you want to reject this quotation?";
        }

        new AlertDialog.Builder(this)
                .setTitle(decision.equals("Accepted")
                        ? "Accept Quotation?"
                        : "Reject Quotation?")
                .setMessage(decision.equals("Accepted")
                        ? "Do you want to accept this vendor quotation?\n\n" + message
                        : message)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(decision, (dialog, which) -> {

                    if (decision.equals("Accepted")) {

                        double advanceAmount = price * advancePercent / 100.0;
                        double remainingAmount = price - advanceAmount;

                        db.collection("eventRequests")
                                .document(document.getId())
                                .update(
                                        "status", "Accepted",
                                        timestampField, FieldValue.serverTimestamp(),
                                        "acceptedPrice", price,
                                        "acceptedAdvancePercent", advancePercent,
                                        "acceptedAdvanceAmount", advanceAmount,
                                        "acceptedRemainingAmount", remainingAmount,
                                        "paymentStatus", "Pending",
                                        "acceptedQuoteType", isFinalQuote
                                                ? "FinalQuote"
                                                : "InitialQuote"
                                )
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this,
                                            "Quotation accepted!",
                                            Toast.LENGTH_SHORT).show();

                                    startPaymentDemo(
                                            document.getId(),
                                            price,
                                            advanceAmount,
                                            remainingAmount
                                    );
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        "Unable to accept quotation: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show());

                    } else {

                        db.collection("eventRequests")
                                .document(document.getId())
                                .update(
                                        "status", "Rejected",
                                        timestampField, FieldValue.serverTimestamp()
                                )
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this,
                                            "Quotation rejected.",
                                            Toast.LENGTH_SHORT).show();

                                    loadEventRequests();
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        "Unable to reject quotation: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show());
                    }
                })
                .show();
    }

    private void startPaymentDemo(String requestId,
                                  double totalAmount,
                                  double advanceAmount,
                                  double remainingAmount) {

        if (requestId == null || requestId.trim().isEmpty()
                || totalAmount <= 0
                || advanceAmount <= 0
                || remainingAmount < 0) {

            Toast.makeText(this,
                    "Payment details not available.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        android.content.Intent intent = new android.content.Intent(
                CustomerMyBookingsActivity.this,
                PaymentDemoActivity.class
        );

        intent.putExtra("requestId", requestId);
        intent.putExtra("totalAmount", totalAmount);
        intent.putExtra("advanceAmount", advanceAmount);
        intent.putExtra("remainingAmount", remainingAmount);

        startActivityForResult(intent, PAYMENT_DEMO_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    android.content.Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PAYMENT_DEMO_REQUEST) {
            loadEventRequests();
        }
    }

    private LinearLayout createCardContainer() {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.WHITE);
        cardBg.setCornerRadius(22);
        card.setBackground(cardBg);
        card.setElevation(4);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);

        cardParams.setMargins(0, 0, 0, 18);
        card.setLayoutParams(cardParams);

        return card;
    }

    private TextView createCardTitle(String text) {

        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(20);
        title.setTextColor(Color.rgb(75, 50, 120));
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, 0, 0, 12);

        return title;
    }

    private void addStatusPill(LinearLayout card, String status) {

        TextView statusView = new TextView(this);
        statusView.setText("Status: " + formatStatus(status));
        statusView.setTextSize(14);
        statusView.setTypeface(null, Typeface.BOLD);
        statusView.setPadding(14, 10, 14, 10);
        statusView.setGravity(Gravity.CENTER);

        GradientDrawable statusBg = new GradientDrawable();
        statusBg.setCornerRadius(30);

        if (status.equals("Accepted")) {

            statusBg.setColor(Color.rgb(220, 245, 225));
            statusView.setTextColor(Color.rgb(30, 130, 65));

        } else if (status.equals("Rejected")) {

            statusBg.setColor(Color.rgb(255, 225, 225));
            statusView.setTextColor(Color.rgb(190, 45, 45));

        } else if (status.equals("NegotiationRequested")) {

            statusBg.setColor(Color.rgb(255, 235, 195));
            statusView.setTextColor(Color.rgb(165, 100, 15));

        } else if (status.equals("FinalQuoteSent") || status.equals("QuoteSent")) {

            statusBg.setColor(Color.rgb(225, 235, 255));
            statusView.setTextColor(Color.rgb(55, 85, 170));

        } else {

            statusBg.setColor(Color.rgb(255, 240, 210));
            statusView.setTextColor(Color.rgb(180, 115, 20));
        }

        statusView.setBackground(statusBg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 0, 0, 16);
        statusView.setLayoutParams(params);

        card.addView(statusView);
    }

    private String formatStatus(String status) {

        if (status == null || status.isEmpty()) return "Pending";

        switch (status) {
            case "RequestSent":
                return "Request Sent";

            case "QuoteSent":
                return "Quote Sent";

            case "NegotiationRequested":
                return "Negotiation Requested";

            case "FinalQuoteSent":
                return "Final Quote Sent";

            case "Accepted":
                return "Accepted";

            case "Rejected":
                return "Rejected";

            default:
                return status;
        }
    }

    private Button createActionButton(String text, int backgroundColor) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setTextSize(14);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(backgroundColor);
        bg.setCornerRadius(18);
        button.setBackground(bg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 8, 0, 0);
        button.setLayoutParams(params);

        return button;
    }

    private TextView createSmallInfoText(String text) {

        TextView info = new TextView(this);
        info.setText(text);
        info.setTextSize(14);
        info.setTextColor(Color.rgb(100, 85, 120));
        info.setPadding(0, 8, 0, 12);

        return info;
    }

    private String getstringValue(DocumentSnapshot document,
                                  String field, String fallback) {

        Object value = document.get(field);

        return value == null ? fallback : String.valueOf(value);
    }

    private String getStringValue(DocumentSnapshot document,
                                  String field, String fallback) {

        String value = document.getString(field);

        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private Double getNumber(DocumentSnapshot document, String field) {

        Object value = document.get(field);

        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }

        if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        return null;
    }

    private String formatCurrency(double amount) {

        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "IN"));
        nf.setMaximumFractionDigits(2);
        nf.setMinimumFractionDigits(0);

        return "₹ " + nf.format(amount);
    }

    private String formatCurrencyString(String value) {

        try {
            return formatCurrency(Double.parseDouble(value));
        } catch (Exception e) {
            return value;
        }
    }

    private void loadBookings() {

        String customerUid = auth.getCurrentUser().getUid();

        db.collection("bookings")
                .whereEqualTo("customerUid", customerUid)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    tvLoading.setVisibility(View.GONE);
                    allBookings.clear();
                    allBookings.addAll(querySnapshot.getDocuments());

                    if (allBookings.isEmpty()) {
                        showEmptyBookings();
                        return;
                    }

                    setupMonthFilter();
                    setupStatusFilter();
                    setupCategoryFilter();
                    setupVendorFilter();

                    applyFilters();
                })
                .addOnFailureListener(e -> {

                    tvLoading.setVisibility(View.VISIBLE);
                    tvLoading.setText("Unable to load bookings.");

                    Toast.makeText(this, "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void setupMonthFilter() {

        List<String> months = new ArrayList<>();
        Collections.addAll(months, monthNames);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, months);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);

        spinnerMonth.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               View view, int position, long id) {

                        selectedMonth = months.get(position);

                        if (!suppressFilterCallbacks) {
                            applyFilters();
                        }
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    }
                });
    }

    private void setupStatusFilter() {

        List<String> statuses = new ArrayList<>();
        Collections.addAll(statuses, statusNames);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerStatus.setAdapter(adapter);

        spinnerStatus.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               View view, int position, long id) {

                        selectedStatus = statuses.get(position);

                        if (!suppressFilterCallbacks) {
                            applyFilters();
                        }
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    }
                });
    }

    private void setupCategoryFilter() {

        Set<String> categorySet = new HashSet<>();
        categorySet.add("All Categories");

        for (DocumentSnapshot document : allBookings) {

            String category = document.getString("category");

            if (category != null && !category.trim().isEmpty()) {
                categorySet.add(category);
            }
        }

        List<String> categories = new ArrayList<>(categorySet);
        Collections.sort(categories);

        categories.remove("All Categories");
        categories.add(0, "All Categories");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerCategory.setAdapter(adapter);

        spinnerCategory.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               View view, int position, long id) {

                        selectedCategory = categories.get(position);

                        if (!suppressFilterCallbacks) {
                            applyFilters();
                        }
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    }
                });
    }

    private void setupVendorFilter() {

        Set<String> vendorSet = new HashSet<>();
        vendorSet.add("All Vendors");

        for (DocumentSnapshot document : allBookings) {

            String vendorName = document.getString("vendorName");

            if (vendorName != null && !vendorName.trim().isEmpty()) {
                vendorSet.add(vendorName);
            }
        }

        List<String> vendors = new ArrayList<>(vendorSet);
        Collections.sort(vendors);

        vendors.remove("All Vendors");
        vendors.add(0, "All Vendors");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, vendors);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerVendor.setAdapter(adapter);

        spinnerVendor.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent,
                                               View view, int position, long id) {

                        selectedVendor = vendors.get(position);

                        if (!suppressFilterCallbacks) {
                            applyFilters();
                        }
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    }
                });
    }

    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {

                    selectedDate = String.format(Locale.US,
                            "%04d-%02d-%02d", year, month + 1, dayOfMonth);

                    btnDateFilter.setText("📅  " + selectedDate);

                    applyFilters();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        dialog.show();
    }

    private boolean matchesMonth(String eventDate) {

        if (selectedMonth.equals("All Months")) return true;

        if (eventDate == null || eventDate.length() < 7) return false;

        try {

            int monthNumber = Integer.parseInt(eventDate.substring(5, 7));

            if (monthNumber < 1 || monthNumber > 12) return false;

            return monthNames[monthNumber].equals(selectedMonth);

        } catch (Exception e) {
            return false;
        }
    }

    private void applyFilters() {

        if (bookingsContainer == null || allBookings == null) return;

        bookingsContainer.removeAllViews();

        int count = 0;

        for (DocumentSnapshot document : allBookings) {

            String category = document.getString("category");
            String vendorName = document.getString("vendorName");
            String eventDate = document.getString("eventDate");
            String status = document.getString("status");

            if (category == null) category = "";
            if (vendorName == null) vendorName = "";
            if (eventDate == null) eventDate = "";
            if (status == null) status = "Pending";

            boolean categoryMatch = selectedCategory.equals("All Categories")
                    || selectedCategory.equalsIgnoreCase(category);

            boolean vendorMatch = selectedVendor.equals("All Vendors")
                    || selectedVendor.equalsIgnoreCase(vendorName);

            boolean dateMatch = selectedDate.isEmpty()
                    || selectedDate.equals(eventDate);

            boolean monthMatch = matchesMonth(eventDate);

            boolean statusMatch = selectedStatus.equals("All Status")
                    || selectedStatus.equalsIgnoreCase(status);

            if (categoryMatch && vendorMatch && dateMatch && monthMatch && statusMatch) {

                addBookingCard(document);
                count++;
            }
        }

        updateFilterInfo(count);

        if (count == 0) {
            showNoFilterResults();
        }
    }

    private void updateFilterInfo(int count) {

        StringBuilder info = new StringBuilder();

        info.append("Showing ").append(count)
                .append(count == 1 ? " booking" : " bookings");

        if (!selectedMonth.equals("All Months")) {
            info.append(" • ").append(selectedMonth);
        }

        if (!selectedStatus.equals("All Status")) {
            info.append(" • ").append(selectedStatus);
        }

        if (!selectedCategory.equals("All Categories")) {
            info.append(" • ").append(selectedCategory);
        }

        if (!selectedVendor.equals("All Vendors")) {
            info.append(" • ").append(selectedVendor);
        }

        if (!selectedDate.isEmpty()) {
            info.append(" • ").append(selectedDate);
        }

        tvFilterInfo.setText(info.toString());
    }

    private void clearFilters() {

        suppressFilterCallbacks = true;

        selectedMonth = "All Months";
        selectedStatus = "All Status";
        selectedCategory = "All Categories";
        selectedVendor = "All Vendors";
        selectedDate = "";

        if (spinnerMonth != null && spinnerMonth.getAdapter() != null) {
            spinnerMonth.setSelection(0);
        }

        if (spinnerStatus != null && spinnerStatus.getAdapter() != null) {
            spinnerStatus.setSelection(0);
        }

        if (spinnerCategory != null && spinnerCategory.getAdapter() != null) {
            spinnerCategory.setSelection(0);
        }

        if (spinnerVendor != null && spinnerVendor.getAdapter() != null) {
            spinnerVendor.setSelection(0);
        }

        if (btnDateFilter != null) {
            btnDateFilter.setText("📅 Select Event Date");
        }

        suppressFilterCallbacks = false;

        applyFilters();

        Toast.makeText(this, "All filters cleared", Toast.LENGTH_SHORT).show();
    }

    private void showEmptyBookings() {

        bookingsContainer.removeAllViews();

        TextView empty = new TextView(this);

        empty.setText("📋\n\nNo bookings yet!\nAccepted event quotations will be shown above. Existing bookings appear here.");
        empty.setTextSize(17);
        empty.setTextColor(Color.rgb(100, 85, 120));
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(20, 50, 20, 50);

        bookingsContainer.addView(empty);

        updateFilterInfo(0);
    }

    private void showNoFilterResults() {

        TextView empty = new TextView(this);

        empty.setText("🔍\n\nNo bookings found for selected filters.\nTry changing or clearing the filters.");
        empty.setTextSize(16);
        empty.setTextColor(Color.rgb(100, 85, 120));
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(20, 35, 20, 35);

        bookingsContainer.addView(empty);
    }

    private void addBookingCard(DocumentSnapshot document) {

        String vendorName = document.getString("vendorName");
        String serviceName = document.getString("serviceName");
        String category = document.getString("category");
        String eventDate = document.getString("eventDate");
        String eventName = document.getString("eventName");
        String note = document.getString("note");
        String status = document.getString("status");

        Double price = getNumber(document, "price");

        if (vendorName == null) vendorName = "Vendor";
        if (serviceName == null) serviceName = "Service";
        if (category == null) category = "-";
        if (eventDate == null) eventDate = "-";

        if (eventName == null || eventName.trim().isEmpty()) {
            eventName = "-";
        }

        if (note == null || note.trim().isEmpty()) {
            note = "No special note";
        }

        if (status == null) status = "Pending";
        if (price == null) price = 0.0;

        LinearLayout card = createCardContainer();

        card.addView(createCardTitle("🎉  " + serviceName));
        addStatusPill(card, status);

        addInfo(card, "Event Name", eventName);
        addInfo(card, "Vendor", vendorName);
        addInfo(card, "Category", category);
        addInfo(card, "Event Date", eventDate);
        addInfo(card, "Price", formatCurrency(price));
        addInfo(card, "Special Note", note);

        bookingsContainer.addView(card);
    }

    private void addInfo(LinearLayout container, String label, String value) {

        TextView textView = new TextView(this);

        textView.setText(label + "\n" + value);
        textView.setTextSize(15);
        textView.setTextColor(Color.rgb(75, 65, 95));
        textView.setPadding(0, 0, 0, 14);

        container.addView(textView);
    }
}
