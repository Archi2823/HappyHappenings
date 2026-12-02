
package com.archi.happyhappenings;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

public class UserDashboardActivity extends Activity {

    private LinearLayout categoryContainer;

    private final String[] categories = {
            "Catering",
            "Dresses",
            "Photography",
            "Decoration",
            "Music & DJ",
            "Venue",
            "Makeup",
            "Invitations"
    };

    private final String[] categoryIcons = {
            "🍽️", "👗", "📸", "🎊",
            "🎵", "🏛️", "💄", "💌"
    };

    // Each category has its own image resource.
    private final String[] categoryImages = {
            "category_catering",
            "category_dresses",
            "category_photography",
            "category_decoration",
            "category_music",
            "category_venue",
            "category_makeup",
            "category_invitations"
    };

    private final int purple = Color.rgb(108, 66, 193);
    private final int darkPurple = Color.rgb(65, 35, 115);
    private final int backgroundColor = Color.rgb(248, 246, 255);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createDashboard();
    }

    private void createDashboard() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(backgroundColor);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(20), dp(20), dp(20), dp(24));

        scrollView.addView(mainLayout);

        // HEADER
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(20));

        TextView menuIcon = new TextView(this);
        menuIcon.setText("☰");
        menuIcon.setTextSize(30);
        menuIcon.setTextColor(purple);
        menuIcon.setPadding(dp(4), 0, dp(12), 0);

        menuIcon.setOnClickListener(v -> showMenu());

        header.addView(menuIcon);

        TextView appTitle = new TextView(this);
        appTitle.setText("✨ Happy\n    Happenings");
        appTitle.setTextSize(21);
        appTitle.setTextColor(purple);
        appTitle.setTypeface(null, Typeface.BOLD);
        appTitle.setLayoutParams(
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1)
        );

        header.addView(appTitle);

        TextView notification = new TextView(this);
        notification.setText("🔔");
        notification.setTextSize(25);
        notification.setPadding(dp(8), 0, dp(8), 0);

        header.addView(notification);

        mainLayout.addView(header);

        // WELCOME BANNER
        LinearLayout welcomeCard = new LinearLayout(this);
        welcomeCard.setOrientation(LinearLayout.VERTICAL);
        welcomeCard.setPadding(dp(22), dp(24), dp(22), dp(24));

        GradientDrawable welcomeBg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{
                        Color.rgb(125, 65, 220),
                        Color.rgb(79, 35, 150)
                }
        );

        welcomeBg.setCornerRadius(dp(24));
        welcomeCard.setBackground(welcomeBg);
        welcomeCard.setElevation(dp(5));

        TextView welcome = new TextView(this);
        welcome.setText("Welcome Back! 👋");
        welcome.setTextSize(25);
        welcome.setTextColor(Color.WHITE);
        welcome.setTypeface(null, Typeface.BOLD);

        welcomeCard.addView(welcome);

        TextView welcomeSubtitle = new TextView(this);
        welcomeSubtitle.setText(
                "Let's plan something amazing\nfor your special occasion!"
        );
        welcomeSubtitle.setTextSize(15);
        welcomeSubtitle.setTextColor(Color.WHITE);
        welcomeSubtitle.setPadding(0, dp(10), 0, 0);

        welcomeCard.addView(welcomeSubtitle);

        LinearLayout.LayoutParams welcomeParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        welcomeParams.setMargins(0, 0, 0, dp(24));
        welcomeCard.setLayoutParams(welcomeParams);

        mainLayout.addView(welcomeCard);

        // MY BOOKINGS
        LinearLayout bookingsCard = createQuickCard(
                "📅",
                "My Bookings",
                "Track your bookings and events",
                Color.rgb(239, 225, 255)
        );

        bookingsCard.setOnClickListener(v -> {
            startActivity(new Intent(
                    UserDashboardActivity.this,
                    CustomerMyBookingsActivity.class
            ));
        });

        mainLayout.addView(bookingsCard);

        // CATEGORY HEADING
        LinearLayout headingRow = new LinearLayout(this);
        headingRow.setOrientation(LinearLayout.HORIZONTAL);
        headingRow.setGravity(Gravity.CENTER_VERTICAL);
        headingRow.setPadding(0, dp(22), 0, dp(14));

        TextView categoryHeading = new TextView(this);
        categoryHeading.setText("Explore Our Services");
        categoryHeading.setTextSize(23);
        categoryHeading.setTextColor(darkPurple);
        categoryHeading.setTypeface(null, Typeface.BOLD);

        headingRow.addView(categoryHeading);

        mainLayout.addView(headingRow);

        // CATEGORY GRID
        categoryContainer = new LinearLayout(this);
        categoryContainer.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < categories.length; i += 2) {

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.TOP);

            addCategory(row, i);

            if (i + 1 < categories.length) {
                addCategory(row, i + 1);
            }

            categoryContainer.addView(row);
        }

        mainLayout.addView(categoryContainer);

        // LOGOUT BUTTON
        TextView logout = new TextView(this);
        logout.setText("Logout");
        logout.setTextSize(16);
        logout.setTextColor(Color.WHITE);
        logout.setTypeface(null, Typeface.BOLD);
        logout.setGravity(Gravity.CENTER);
        logout.setPadding(0, dp(16), 0, dp(16));

        GradientDrawable logoutBg = new GradientDrawable();
        logoutBg.setColor(purple);
        logoutBg.setCornerRadius(dp(18));
        logout.setBackground(logoutBg);
        logout.setElevation(dp(3));

        LinearLayout.LayoutParams logoutParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        logoutParams.setMargins(0, dp(24), 0, dp(12));
        logout.setLayoutParams(logoutParams);

        logout.setOnClickListener(v -> logoutUser());

        mainLayout.addView(logout);

        setContentView(scrollView);
    }

    // CATEGORY CARD WITH CATEGORY-SPECIFIC IMAGE
    private void addCategory(LinearLayout row, int index) {

        String category = categories[index];
        String icon = categoryIcons[index];
        String imageName = categoryImages[index];

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipToOutline(true);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.WHITE);
        cardBg.setCornerRadius(dp(18));

        card.setBackground(cardBg);
        card.setElevation(dp(4));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        cardParams.setMargins(dp(4), dp(4), dp(4), dp(14));
        card.setLayoutParams(cardParams);

        // Category image
        ImageView image = new ImageView(this);

        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        int imageResource = getResources().getIdentifier(
                imageName,
                "drawable",
                getPackageName()
        );

        if (imageResource != 0) {
            image.setImageResource(imageResource);
        } else {
            GradientDrawable placeholder = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{
                            Color.rgb(225, 207, 255),
                            Color.rgb(245, 235, 255)
                    }
            );

            image.setBackground(placeholder);
            image.setImageResource(android.R.drawable.ic_menu_gallery);
            image.setScaleType(ImageView.ScaleType.CENTER);
            image.setPadding(dp(45), dp(35), dp(45), dp(35));
        }

        card.addView(
                image,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(125)
                )
        );

        // Category name
        TextView name = new TextView(this);
        name.setText(icon + "   " + category);
        name.setTextSize(15);
        name.setTextColor(darkPurple);
        name.setTypeface(null, Typeface.BOLD);
        name.setGravity(Gravity.CENTER_VERTICAL);
        name.setPadding(dp(10), dp(13), dp(8), dp(13));

        card.addView(name);

        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    UserDashboardActivity.this,
                    VendorsListActivity.class
            );

            intent.putExtra("category", category);
            startActivity(intent);
        });

        row.addView(card);
    }

    // QUICK ACCESS CARD
    private LinearLayout createQuickCard(
            String icon,
            String title,
            String subtitle,
            int color) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(18), dp(17), dp(18), dp(17));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(20));

        card.setBackground(bg);
        card.setElevation(dp(3));

        TextView iconView = new TextView(this);
        iconView.setText(icon);
        iconView.setTextSize(30);

        card.addView(iconView);

        LinearLayout textContainer = new LinearLayout(this);
        textContainer.setOrientation(LinearLayout.VERTICAL);
        textContainer.setPadding(dp(16), 0, 0, 0);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(18);
        titleView.setTextColor(darkPurple);
        titleView.setTypeface(null, Typeface.BOLD);

        textContainer.addView(titleView);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextSize(13);
        subtitleView.setTextColor(Color.rgb(105, 80, 135));
        subtitleView.setPadding(0, dp(4), 0, 0);

        textContainer.addView(subtitleView);

        card.addView(
                textContainer,
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView arrow = new TextView(this);
        arrow.setText("➜");
        arrow.setTextSize(24);
        arrow.setTextColor(purple);

        card.addView(arrow);

        return card;
    }

    private void showMenu() {

        String[] options = {
                "My Bookings",
                "Logout"
        };

        new android.app.AlertDialog.Builder(this)
                .setTitle("Happy Happenings")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {

                        startActivity(new Intent(
                                UserDashboardActivity.this,
                                CustomerMyBookingsActivity.class
                        ));

                    } else if (which == 1) {
                        logoutUser();
                    }
                })
                .show();
    }

    private void logoutUser() {

        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(
                UserDashboardActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
