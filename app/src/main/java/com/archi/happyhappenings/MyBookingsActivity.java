package com.archi.happyhappenings;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyBookingsActivity extends Activity {
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private LinearLayout bookingsContainer;
    private LinearLayout eventRequestsContainer;
    private LinearLayout filterContainer;
    private TextView tvStatus;
    private TextView tvEventRequestsStatus;
    private String vendorUid;
    private String selectedStatus = "All";
    private List<DocumentSnapshot> allBookings = new ArrayList<>();
    private List<DocumentSnapshot> allEventRequests = new ArrayList<>();
    private boolean actionInProgress = false;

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
        vendorUid = auth.getCurrentUser().getUid();
        createScreen();
        loadBookings();
        loadEventRequests();
    }

    private void createScreen() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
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

        TextView tvAppTitle = new TextView(this);
        tvAppTitle.setText("Happy Happenings");
        tvAppTitle.setTextSize(25);
        tvAppTitle.setTextColor(Color.rgb(108, 66, 193));
        tvAppTitle.setTypeface(null, Typeface.BOLD);
        tvAppTitle.setGravity(Gravity.CENTER);
        tvAppTitle.setPadding(0, 0, 0, 20);
        root.addView(tvAppTitle);

        TextView tvRequestsHeading = heading("Incoming Event Requests");
        root.addView(tvRequestsHeading);
        TextView tvRequestsSubtitle = new TextView(this);
        tvRequestsSubtitle.setText("Review customer event details and send your quotation");
        tvRequestsSubtitle.setTextSize(14);
        tvRequestsSubtitle.setTextColor(Color.GRAY);
        tvRequestsSubtitle.setPadding(0, 8, 0, 12);
        root.addView(tvRequestsSubtitle);

        tvEventRequestsStatus = statusText("Loading event requests...");
        root.addView(tvEventRequestsStatus);
        eventRequestsContainer = new LinearLayout(this);
        eventRequestsContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(eventRequestsContainer);

        TextView dividerHeading = heading("My Bookings");
        dividerHeading.setPadding(0, 22, 0, 0);
        root.addView(dividerHeading);
        TextView tvSubtitle = new TextView(this);
        tvSubtitle.setText("View and manage existing booking requests from customers");
        tvSubtitle.setTextSize(14);
        tvSubtitle.setTextColor(Color.GRAY);
        tvSubtitle.setPadding(0, 8, 0, 20);
        root.addView(tvSubtitle);

        filterContainer = new LinearLayout(this);
        filterContainer.setOrientation(LinearLayout.HORIZONTAL);
        filterContainer.setPadding(0, 0, 0, 12);
        String[] filters = {"All", "Pending", "Accepted", "Rejected"};
        for (String filter : filters) {
            Button filterButton = createFilterButton(filter);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            params.setMargins(3, 3, 3, 3);
            filterButton.setLayoutParams(params);
            filterContainer.addView(filterButton);
        }
        root.addView(filterContainer);
        tvStatus = statusText("Loading bookings...");
        root.addView(tvStatus);
        bookingsContainer = new LinearLayout(this);
        bookingsContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(bookingsContainer);
        scrollView.addView(root);
        setContentView(scrollView);
        updateFilterButtons();
    }

    private TextView heading(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(24);
        tv.setTextColor(Color.rgb(45, 35, 65));
        tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private TextView statusText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(15);
        tv.setTextColor(Color.GRAY);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(10, 24, 10, 24);
        return tv;
    }

    private Button createFilterButton(String filter) {
        Button button = new Button(this);
        button.setText(filter);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setPadding(2, 8, 2, 8);
        button.setOnClickListener(v -> {
            selectedStatus = filter;
            updateFilterButtons();
            renderBookings();
        });
        return button;
    }

    private void updateFilterButtons() {
        for (int i = 0; i < filterContainer.getChildCount(); i++) {
            Button button = (Button) filterContainer.getChildAt(i);
            String filter = button.getText().toString();
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(18);
            if (filter.equals(selectedStatus)) {
                bg.setColor(Color.rgb(108, 66, 193));
                button.setTextColor(Color.WHITE);
            } else {
                bg.setColor(Color.WHITE);
                bg.setStroke(2, Color.rgb(220, 210, 240));
                button.setTextColor(Color.rgb(90, 70, 110));
            }
            button.setBackground(bg);
        }
    }

    private void loadBookings() {
        tvStatus.setText("Loading bookings...");
        tvStatus.setVisibility(TextView.VISIBLE);
        bookingsContainer.removeAllViews();
        db.collection("bookings").whereEqualTo("vendorUid", vendorUid).get()
                .addOnSuccessListener(querySnapshot -> {
                    allBookings.clear();
                    allBookings.addAll(querySnapshot.getDocuments());
                    renderBookings();
                })
                .addOnFailureListener(e -> {
                    tvStatus.setText("Unable to load bookings.");
                    tvStatus.setVisibility(TextView.VISIBLE);
                    Toast.makeText(MyBookingsActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void renderBookings() {
        bookingsContainer.removeAllViews();
        if (allBookings.isEmpty()) {
            tvStatus.setText("You don't have any bookings yet.");
            tvStatus.setVisibility(TextView.VISIBLE);
            return;
        }
        int filteredCount = 0;
        for (DocumentSnapshot document : allBookings) {
            String status = document.getString("status");
            if (status == null || status.trim().isEmpty()) status = "Pending";
            if ("All".equals(selectedStatus) || selectedStatus.equalsIgnoreCase(status)) {
                addBookingCard(document);
                filteredCount++;
            }
        }
        if (filteredCount == 0) {
            tvStatus.setText("No " + selectedStatus.toLowerCase() + " bookings found.");
            tvStatus.setVisibility(TextView.VISIBLE);
        } else {
            tvStatus.setVisibility(TextView.GONE);
        }
    }

    private void addBookingCard(DocumentSnapshot document) {
        String customerEmail = valueOr(document.getString("customerEmail"), "Customer");
        String eventName = valueOr(document.getString("eventName"), "Not specified");
        String serviceName = valueOr(document.getString("serviceName"), "Service");
        String category = valueOr(document.getString("category"), "Services");
        String eventDate = valueOr(document.getString("eventDate"), "Not specified");
        String note = valueOr(document.getString("note"), "No message added");
        String status = valueOr(document.getString("status"), "Pending");
        double price = numberValue(document.get("price"));

        LinearLayout card = createCard();
        TextView tvService = new TextView(this);
        tvService.setText(serviceName);
        tvService.setTextSize(20);
        tvService.setTextColor(Color.rgb(65, 45, 100));
        tvService.setTypeface(null, Typeface.BOLD);
        card.addView(tvService);
        addInfo(card, "Customer", customerEmail);
        addInfo(card, "Event Name", eventName);
        addInfo(card, "Category", category);
        addInfo(card, "Event Date", eventDate);
        if (price > 0) addInfo(card, "Price", "₹ " + formatMoney(price));

        TextView tvMessageHeading = new TextView(this);
        tvMessageHeading.setText("Customer Message");
        tvMessageHeading.setTextSize(15);
        tvMessageHeading.setTextColor(Color.rgb(65, 45, 100));
        tvMessageHeading.setTypeface(null, Typeface.BOLD);
        tvMessageHeading.setPadding(0, 18, 0, 8);
        card.addView(tvMessageHeading);
        TextView tvMessage = new TextView(this);
        tvMessage.setText(note);
        tvMessage.setTextSize(15);
        tvMessage.setTextColor(Color.rgb(80, 70, 90));
        tvMessage.setPadding(14, 14, 14, 14);
        GradientDrawable messageBg = new GradientDrawable();
        messageBg.setColor(Color.rgb(246, 243, 252));
        messageBg.setCornerRadius(14);
        tvMessage.setBackground(messageBg);
        card.addView(tvMessage);

        TextView tvBookingStatus = new TextView(this);
        tvBookingStatus.setText("Status: " + status);
        tvBookingStatus.setTextSize(15);
        tvBookingStatus.setTypeface(null, Typeface.BOLD);
        tvBookingStatus.setPadding(0, 16, 0, 12);
        if ("Accepted".equalsIgnoreCase(status)) tvBookingStatus.setTextColor(Color.rgb(46, 125, 50));
        else if ("Rejected".equalsIgnoreCase(status)) tvBookingStatus.setTextColor(Color.rgb(198, 40, 40));
        else tvBookingStatus.setTextColor(Color.rgb(230, 145, 20));
        card.addView(tvBookingStatus);

        if ("Pending".equalsIgnoreCase(status)) {
            LinearLayout buttonRow = new LinearLayout(this);
            buttonRow.setOrientation(LinearLayout.HORIZONTAL);
            buttonRow.setPadding(0, 8, 0, 0);
            Button btnAccept = styledButton("Accept", Color.rgb(46, 125, 50));
            Button btnReject = styledButton("Reject", Color.rgb(198, 40, 40));
            setEqualButtonLayout(btnAccept, 8, 0, 8, 0);
            setEqualButtonLayout(btnReject, 8, 8, 0, 0);
            String bookingId = document.getId();
            btnAccept.setOnClickListener(v -> showConfirmation(bookingId, "Accepted"));
            btnReject.setOnClickListener(v -> showConfirmation(bookingId, "Rejected"));
            buttonRow.addView(btnAccept);
            buttonRow.addView(btnReject);
            card.addView(buttonRow);
        }
        bookingsContainer.addView(card);
    }


    private void loadEventRequests() {
        tvEventRequestsStatus.setText("Loading event requests...");
        tvEventRequestsStatus.setVisibility(TextView.VISIBLE);
        eventRequestsContainer.removeAllViews();
        db.collection("eventRequests").whereEqualTo("vendorUid", vendorUid).get()
                .addOnSuccessListener(querySnapshot -> {
                    allEventRequests.clear();
                    allEventRequests.addAll(querySnapshot.getDocuments());
                    renderEventRequests();
                })
                .addOnFailureListener(e -> {
                    tvEventRequestsStatus.setText("Unable to load event requests.");
                    Toast.makeText(MyBookingsActivity.this, "Event requests error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void renderEventRequests() {
        eventRequestsContainer.removeAllViews();
        if (allEventRequests.isEmpty()) {
            tvEventRequestsStatus.setText("No event requests received yet.");
            tvEventRequestsStatus.setVisibility(TextView.VISIBLE);
            return;
        }
        int shown = 0;
        for (DocumentSnapshot doc : allEventRequests) {
            addEventRequestCard(doc);
            shown++;
        }
        tvEventRequestsStatus.setVisibility(shown == 0 ? TextView.VISIBLE : TextView.GONE);
    }

    private void addEventRequestCard(DocumentSnapshot document) {
        String eventName = valueOr(document.getString("eventName"), "Event request");
        String customerEmail = valueOr(document.getString("customerEmail"), "Customer");
        String eventDate = valueOr(document.getString("eventDate"), "Not specified");
        String location = valueOr(document.getString("eventLocation"), "Not specified");
        String guestCount = valueOr(document.get("guestCount"), "Not specified");
        String requirements = valueOr(document.getString("requirements"), "No additional requirements");
        String services = valueOr(document.get("requiredServices"), "Not specified");
        String status = valueOr(document.getString("status"), "RequestSent");
        Object budgetObject = document.get("budget");

        LinearLayout card = createCard();
        TextView title = new TextView(this);
        title.setText(eventName);
        title.setTextSize(20);
        title.setTextColor(Color.rgb(65, 45, 100));
        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);
        addInfo(card, "Customer", customerEmail);
        addInfo(card, "Event Date", eventDate);
        addInfo(card, "Location", location);
        addInfo(card, "Guest Count", guestCount);
        addInfo(card, "Required Services", services);
        if (budgetObject instanceof Number && numberValue(budgetObject) > 0) addInfo(card, "Customer Budget", "₹ " + formatMoney(numberValue(budgetObject)));
        addInfo(card, "Requirements", requirements);
        addInfo(card, "Status", status);

        if ("RequestSent".equalsIgnoreCase(status)) {
            Button quoteButton = styledButton("Send Quotation", Color.rgb(108, 66, 193));
            quoteButton.setOnClickListener(v -> showQuotationDialog(document, false));
            card.addView(quoteButton);
        } else if ("NegotiationRequested".equalsIgnoreCase(status)) {
            Object negotiationBudget = document.get("negotiationBudget");
            String negotiationMessage = valueOr(document.getString("negotiationMessage"), "No negotiation message");
            if (negotiationBudget instanceof Number) addInfo(card, "Customer Counter Budget", "₹ " + formatMoney(numberValue(negotiationBudget)));
            addInfo(card, "Customer Negotiation Message", negotiationMessage);
            Button finalQuoteButton = styledButton("Send Final Quotation", Color.rgb(108, 66, 193));
            finalQuoteButton.setOnClickListener(v -> showQuotationDialog(document, true));
            card.addView(finalQuoteButton);
        } else if ("QuoteSent".equalsIgnoreCase(status)) {
            addInfo(card, "Quote Status", "Quotation sent. Waiting for customer's response.");
            displayQuoteDetails(card, document, false);
        } else if ("FinalQuoteSent".equalsIgnoreCase(status)) {
            addInfo(card, "Quote Status", "Final quotation sent. Waiting for customer's decision.");
            displayQuoteDetails(card, document, true);
        } else if ("Accepted".equalsIgnoreCase(status)) {
            displayQuoteDetails(card, document, document.contains("finalQuotePrice"));
            addInfo(card, "Request Status", "Customer accepted the quotation.");
        } else if ("Rejected".equalsIgnoreCase(status)) {
            addInfo(card, "Request Status", "Customer rejected the quotation.");
        }
        eventRequestsContainer.addView(card);
    }


    private void displayQuoteDetails(LinearLayout card, DocumentSnapshot doc, boolean finalQuote) {
        String priceField = finalQuote ? "finalQuotePrice" : "quotePrice";
        String advanceField = finalQuote ? "finalAdvancePercent" : "quoteAdvancePercent";
        String servicesField = finalQuote ? "finalQuoteServices" : "quoteServices";
        String setupField = finalQuote ? "finalQuoteSetupDetails" : "quoteSetupDetails";
        String messageField = finalQuote ? "finalQuoteMessage" : "quoteMessage";
        Object price = doc.get(priceField);
        Object advance = doc.get(advanceField);
        if (price instanceof Number) {
            double total = numberValue(price);
            addInfo(card, finalQuote ? "Final Quotation" : "Quotation", "₹ " + formatMoney(total));
            if (advance instanceof Number) {
                double percent = numberValue(advance);
                double advanceAmount = total * percent / 100.0;
                addInfo(card, "Advance", percent + "% (₹ " + formatMoney(advanceAmount) + ")");
                addInfo(card, "Remaining", "₹ " + formatMoney(total - advanceAmount));
            }
        }
        addInfo(card, "Included Services", valueOr(doc.get(servicesField), "Not specified"));
        addInfo(card, "Setup / Arrangements", valueOr(doc.get(setupField), "Not specified"));
        addInfo(card, "Vendor Message", valueOr(doc.getString(messageField), "No message"));
    }


    private void showQuotationDialog(DocumentSnapshot request, boolean isFinal) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(24, 8, 24, 0);
        EditText priceInput = formInput("Estimated total price (₹)", "e.g. 50000", false);
        EditText advanceInput = formInput("Advance payment (%)", "e.g. 30", false);
        EditText servicesInput = formInput("Services included", "List included services", true);
        EditText setupInput = formInput("Sets / Setup arrangements", "Describe setup, stage, seating, etc.", true);
        EditText messageInput = formInput("Message to customer", "Optional message", true);
        form.addView(priceInput);
        form.addView(advanceInput);
        form.addView(servicesInput);
        form.addView(setupInput);
        form.addView(messageInput);
        ScrollView dialogScroll = new ScrollView(this);
        dialogScroll.addView(form);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isFinal ? "Send Final Quotation" : "Send Quotation")
                .setView(dialogScroll)
                .setPositiveButton("Send", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String priceText = priceInput.getText().toString().trim();
            String advanceText = advanceInput.getText().toString().trim();
            String services = servicesInput.getText().toString().trim();
            String setup = setupInput.getText().toString().trim();
            String message = messageInput.getText().toString().trim();
            if (priceText.isEmpty() || advanceText.isEmpty() || services.isEmpty() || setup.isEmpty()) {
                Toast.makeText(this, "Enter price, advance %, included services and setup details", Toast.LENGTH_SHORT).show();
                return;
            }
            double price;
            double advance;
            try {
                price = Double.parseDouble(priceText);
                advance = Double.parseDouble(advanceText);
            } catch (NumberFormatException ex) {
                Toast.makeText(this, "Enter valid numeric price and advance percentage", Toast.LENGTH_SHORT).show();
                return;
            }
            if (price <= 0 || advance < 0 || advance > 100) {
                Toast.makeText(this, "Price must be above 0 and advance must be between 0 and 100", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            submitQuotation(request.getId(), isFinal, price, advance, services, setup, message);
        }));
        dialog.show();
    }

    private EditText formInput(String label, String hint, boolean multiline) {
        EditText input = new EditText(this);
        input.setHint(label + " — " + hint);
        input.setTextSize(15);
        if (multiline) {
            input.setMinLines(2);
            input.setGravity(Gravity.TOP | Gravity.START);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 6, 0, 6);
        input.setLayoutParams(params);
        return input;
    }

    private void submitQuotation(String requestId, boolean isFinal, double price, double advance, String services, String setup, String message) {
        if (actionInProgress) return;
        actionInProgress = true;
        String targetStatus = isFinal ? "FinalQuoteSent" : "QuoteSent";
        String priceField = isFinal ? "finalQuotePrice" : "quotePrice";
        String advanceField = isFinal ? "finalAdvancePercent" : "quoteAdvancePercent";
        String servicesField = isFinal ? "finalQuoteServices" : "quoteServices";
        String setupField = isFinal ? "finalQuoteSetupDetails" : "quoteSetupDetails";
        String messageField = isFinal ? "finalQuoteMessage" : "quoteMessage";
        String timeField = isFinal ? "finalQuoteAt" : "quoteAt";
        db.collection("eventRequests").document(requestId)
                .update(priceField, price, advanceField, advance, servicesField, services,
                        setupField, setup, messageField, message, timeField, FieldValue.serverTimestamp(),
                        "status", targetStatus)
                .addOnSuccessListener(unused -> {
                    actionInProgress = false;
                    Toast.makeText(this, isFinal ? "Final quotation sent" : "Quotation sent", Toast.LENGTH_SHORT).show();
                    loadEventRequests();
                })
                .addOnFailureListener(e -> {
                    actionInProgress = false;
                    Toast.makeText(this, "Unable to send quotation: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.WHITE);
        cardBg.setCornerRadius(22);
        card.setBackground(cardBg);
        card.setElevation(4);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, 18);
        card.setLayoutParams(cardParams);
        return card;
    }

    private Button styledButton(String label, int color) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(14);
        button.setBackground(bg);
        return button;
    }


    private void setEqualButtonLayout(Button button, int top, int left, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        params.setMargins(left, top, right, bottom);
        button.setLayoutParams(params);
    }


    private void addInfo(LinearLayout card, String label, String value) {
        TextView tv = new TextView(this);
        tv.setText(label + ": " + value);
        tv.setTextSize(15);
        tv.setTextColor(Color.rgb(95, 85, 105));
        tv.setPadding(0, 10, 0, 0);
        card.addView(tv);
    }

    private String valueOr(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private String valueOr(Object value, String fallback) {
        if (value == null) return fallback;
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            if (list.isEmpty()) return fallback;
            StringBuilder builder = new StringBuilder();
            for (Object item : list) {
                if (builder.length() > 0) builder.append(", ");
                builder.append(String.valueOf(item));
            }
            return builder.toString();
        }
        String text = String.valueOf(value).trim();
        return text.isEmpty() ? fallback : text;
    }

    private double numberValue(Object value) {
        if (value instanceof Number) return ((Number) value).doubleValue();
        return 0;
    }

    private String formatMoney(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("en", "IN"));
        nf.setMaximumFractionDigits(2);
        nf.setMinimumFractionDigits(0);
        return nf.format(amount);
    }

    private void showConfirmation(String bookingId, String newStatus) {
        if (actionInProgress) {
            Toast.makeText(this, "Please wait for the current action to finish", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(newStatus + " Booking?")
                .setMessage("Are you sure you want to " + newStatus.toLowerCase() + " this booking?")
                .setPositiveButton("Yes", (dialog, which) -> updateBookingStatus(bookingId, newStatus))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateBookingStatus(String bookingId, String newStatus) {
        if (actionInProgress) return;
        actionInProgress = true;
        db.collection("bookings").document(bookingId)
                .update("status", newStatus, "decision", newStatus, "decisionBy", vendorUid,
                        "decisionAt", FieldValue.serverTimestamp(), "updatedAt", FieldValue.serverTimestamp())
                .addOnSuccessListener(unused -> {
                    actionInProgress = false;
                    Toast.makeText(MyBookingsActivity.this, "Booking " + newStatus + " successfully", Toast.LENGTH_SHORT).show();
                    loadBookings();
                })
                .addOnFailureListener(e -> {
                    actionInProgress = false;
                    Toast.makeText(MyBookingsActivity.this, "Failed to update: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
