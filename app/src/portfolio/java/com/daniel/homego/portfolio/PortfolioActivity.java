package com.daniel.homego.portfolio;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.R;
import com.daniel.homego.Firebase.ChatMessage;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Offline controllers for the original HomeGo XML screens. */
public final class PortfolioActivity extends AppCompatActivity {
    private static final String[] CATEGORIES = {"All", "Wi-Fi", "Pool", "Beach"};
    private static final int NAV_ADD = 1001;

    public static final class Session extends ViewModel {
        final DemoCatalog catalog = new DemoCatalog();
        final DemoConversation conversation = new DemoConversation();
        String query = "";
        int category;
        String title = "", location = "", description = "", weekday = "";
        int weekendPremium = 20;
        boolean wifi, pool, beach;

        void resetDraft() {
            title = location = description = weekday = "";
            weekendPremium = 20;
            wifi = pool = beach = false;
        }
    }

    private Session session;
    private String screen = "explore";
    private boolean fromWishlist;
    private DemoCatalog.Entry detail;
    private boolean chatFromDetail;
    private Runnable captureDraft = () -> { };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        session = new ViewModelProvider(this).get(Session.class);
        showExplore();
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }

    private View page(int layout, String note, int navItem) {
        hideKeyboard();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(getColor(R.color.colorBackground));
        root.setFocusableInTouchMode(true);
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(dp(16), dp(8), dp(16), dp(7));
        banner.setBackgroundColor(getColor(R.color.chipBackground));
        TextView title = new TextView(this);
        title.setText("HomeGo  ·  OFFLINE DEMO");
        title.setTypeface(null, Typeface.BOLD);
        title.setTextSize(15);
        title.setTextColor(getColor(R.color.colorPrimaryDark));
        banner.addView(title);
        TextView description = new TextView(this);
        description.setText(note);
        description.setTextSize(12);
        description.setTextColor(getColor(R.color.textSecondary));
        banner.addView(description);
        root.addView(banner);
        View body = getLayoutInflater().inflate(layout, root, false);
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        if (navItem != 0) root.addView(navigation(navItem));
        setContentView(root);
        root.requestFocus();
        return body;
    }

    private BottomNavigationView navigation(int selected) {
        BottomNavigationView nav = new BottomNavigationView(this);
        nav.inflateMenu(R.menu.home_menu);
        nav.getMenu().removeItem(R.id.trips);
        nav.getMenu().removeItem(R.id.profile);
        nav.getMenu().findItem(R.id.wishlist).setTitle("Wishlist");
        nav.getMenu().add(0, NAV_ADD, 4, "Add home").setIcon(R.drawable.plus);
        nav.setLabelVisibilityMode(1);
        nav.setItemIconTintList(ColorStateList.valueOf(getColor(R.color.colorPrimary)));
        nav.setItemTextColor(ColorStateList.valueOf(getColor(R.color.colorPrimary)));
        nav.setSelectedItemId(selected);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.explore) showExplore();
            else if (id == R.id.wishlist) showWishlist();
            else if (id == R.id.messages) { chatFromDetail = false; showChat(); }
            else if (id == NAV_ADD) { session.resetDraft(); showDescription(); }
            return true;
        });
        return nav;
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus != null) {
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(focus.getWindowToken(), 0);
            focus.clearFocus();
        }
    }

    private void watch(EditText input, Runnable change) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { change.run(); }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void showExplore() {
        screen = "explore";
        fromWishlist = false;
        View body = page(R.layout.activity_search_home, "Fictional listings · no live services", R.id.explore);
        EditText search = body.findViewById(R.id.searchInput);
        search.setText(session.query);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        body.findViewById(R.id.backToProfile).setContentDescription("Clear search");
        body.findViewById(R.id.backToProfile).setOnClickListener(v -> { search.setText(""); hideKeyboard(); });
        body.findViewById(R.id.searchButton).setOnClickListener(v -> hideKeyboard());
        search.setOnEditorActionListener((view, action, event) -> { hideKeyboard(); return true; });
        TabLayout tabs = body.findViewById(R.id.tab_layout);
        tabs.removeAllTabs();
        for (String category : CATEGORIES) tabs.addTab(tabs.newTab().setText(category));
        tabs.selectTab(tabs.getTabAt(session.category));
        RecyclerView list = body.findViewById(R.id.searchResultsRecyclerView);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setClipToPadding(false);
        CardAdapter cards = new CardAdapter();
        list.setAdapter(cards);
        Runnable refresh = () -> {
            session.query = search.getText().toString();
            session.category = Math.max(0, tabs.getSelectedTabPosition());
            List<DemoCatalog.Entry> entries = session.catalog.search(session.query, CATEGORIES[session.category], false);
            cards.replace(entries);
            View empty = body.findViewById(R.id.noResultsLayout);
            ConstraintLayout.LayoutParams emptyParams = (ConstraintLayout.LayoutParams) empty.getLayoutParams();
            emptyParams.topToBottom = entries.isEmpty() ? R.id.tab_layout : R.id.searchResultsRecyclerView;
            emptyParams.verticalBias = 0.5f;
            empty.setLayoutParams(emptyParams);
            empty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
            list.setVisibility(entries.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        };
        watch(search, refresh);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { refresh.run(); }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
        refresh.run();
    }

    private void showWishlist() {
        screen = "wishlist";
        fromWishlist = true;
        View body = page(R.layout.activity_wishlist, "Favorites saved locally for this session", R.id.wishlist);
        body.findViewById(R.id.bottom_navigation).setVisibility(View.GONE);
        List<DemoCatalog.Entry> favorites = session.catalog.search("", "All", true);
        RecyclerView list = body.findViewById(R.id.recyclerView);
        list.setLayoutManager(new LinearLayoutManager(this));
        CardAdapter cards = new CardAdapter();
        cards.replace(favorites);
        list.setAdapter(cards);
        list.setVisibility(favorites.isEmpty() ? View.GONE : View.VISIBLE);
        body.findViewById(R.id.notBook).setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
        body.findViewById(R.id.exploreWishlists).setOnClickListener(v -> showExplore());
    }

    private int photo(String id) {
        if ("coast".equals(id)) return R.drawable.demo_coastal;
        if ("hills".equals(id)) return R.drawable.demo_hills;
        if ("city".equals(id)) return R.drawable.demo_city;
        return R.drawable.house;
    }

    private void setPhoto(ImageView image, String id) {
        int picture = photo(id);
        image.setImageResource(picture);
        image.setScaleType(picture == R.drawable.house ? ImageView.ScaleType.CENTER_INSIDE : ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundColor(getColor(R.color.chipBackground));
        image.setContentDescription(picture == R.drawable.house ? "No photo, illustrative home icon" : "AI-generated interior illustration for a fictional property");
    }

    private String price(Home home) {
        return String.format(Locale.US, "₪%.0f / ₪%.0f", home.getWeekdayPrice(), home.getWeekendPrice());
    }

    private final class CardAdapter extends RecyclerView.Adapter<CardAdapter.Card> {
        private final List<DemoCatalog.Entry> entries = new ArrayList<>();
        void replace(List<DemoCatalog.Entry> values) { entries.clear(); entries.addAll(values); notifyDataSetChanged(); }
        final class Card extends RecyclerView.ViewHolder { Card(View view) { super(view); } }
        @Override public Card onCreateViewHolder(ViewGroup parent, int type) {
            return new Card(getLayoutInflater().inflate(R.layout.item_home, parent, false));
        }
        @Override public void onBindViewHolder(Card holder, int position) {
            DemoCatalog.Entry entry = entries.get(position);
            Home home = entry.home;
            text(holder.itemView, R.id.textName, home.getTitle() + (session.catalog.favorite(entry.id) ? "  ♥" : ""));
            text(holder.itemView, R.id.textPrice, price(home) + "  ·  weekday/weekend");
            text(holder.itemView, R.id.textLocation, home.getAddress());
            setPhoto(holder.itemView.findViewById(R.id.imageHome), entry.id);
            holder.itemView.setOnClickListener(v -> showDetail(entry));
        }
        @Override public int getItemCount() { return entries.size(); }
    }

    private void text(View body, int id, String text) { ((TextView) body.findViewById(id)).setText(text); }

    private void back(View body, Runnable action) {
        View back = body.findViewById(R.id.backToProfile);
        back.setContentDescription("Back");
        back.setOnClickListener(v -> action.run());
        View label = body.findViewById(R.id.textView5);
        if (label instanceof TextView && "Back".contentEquals(((TextView) label).getText())) label.setOnClickListener(v -> action.run());
    }

    private void exitDetail() { if (fromWishlist) showWishlist(); else showExplore(); }

    private void populateAmenities(View body, boolean wifi, boolean pool, boolean beach) {
        ChipGroup group = body.findViewById(R.id.amenitiesChipGroup);
        group.removeAllViews();
        if (wifi) addChip(group, "Wi-Fi");
        if (pool) addChip(group, "Pool");
        if (beach) addChip(group, "Beach access");
        if (group.getChildCount() == 0) addChip(group, "No amenities added");
    }

    private void addChip(ChipGroup group, String title) {
        Chip chip = new Chip(this);
        chip.setText(title);
        chip.setClickable(false);
        group.addView(chip);
    }

    private void propertyImage(View body, String id) {
        ImageView first = body.findViewById(R.id.imageView1);
        setPhoto(first, id);
        ViewGroup.LayoutParams size = first.getLayoutParams();
        size.width = getResources().getDisplayMetrics().widthPixels - dp(32);
        first.setLayoutParams(size);
        int[] others = {R.id.imageView2, R.id.imageView3, R.id.imageView4, R.id.imageView5, R.id.imageView6};
        for (int viewId : others) { View other = body.findViewById(viewId); if (other != null) other.setVisibility(View.GONE); }
    }

    private void showDetail(DemoCatalog.Entry entry) {
        screen = "detail";
        detail = entry;
        Home home = entry.home;
        View body = page(R.layout.activity_home_page, "Fictional property · sample image · booking disabled", 0);
        back(body, this::exitDetail);
        propertyImage(body, entry.id);
        text(body, R.id.houseName, home.getTitle());
        TextView name = body.findViewById(R.id.houseName);
        LinearLayout nameRow = (LinearLayout) name.getParent();
        nameRow.setOrientation(LinearLayout.VERTICAL);
        name.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        TextView priceView = body.findViewById(R.id.price);
        priceView.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        priceView.setText(price(home) + " · weekday/weekend");
        text(body, R.id.firstName, "Hosted by Demo Host");
        ((ImageView) body.findViewById(R.id.profile_image)).setImageResource(R.drawable.logo_profile);
        text(body, R.id.rooms, "Fictional property details");
        text(body, R.id.describtion, home.getDescription1());
        text(body, R.id.location, home.getAddress());
        populateAmenities(body, Boolean.TRUE.equals(home.getWifi()), Boolean.TRUE.equals(home.getPool()), Boolean.TRUE.equals(home.getBeachAccess()));
        Button favorite = body.findViewById(R.id.addToWishlist);
        Runnable update = () -> favorite.setText(session.catalog.favorite(entry.id) ? "Remove from wishlist" : "Add to wishlist");
        update.run();
        favorite.setOnClickListener(v -> { session.catalog.toggleFavorite(entry.id); update.run(); });
        body.findViewById(R.id.message).setOnClickListener(v -> { chatFromDetail = true; showChat(); });
        Button reserve = body.findViewById(R.id.reserve);
        reserve.setText("Booking off");
        reserve.setSingleLine(true);
        reserve.setTextSize(16);
        reserve.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.gray)));
        reserve.setEnabled(false);
    }

    private EditText draftField(LinearLayout parent, String hint, String value) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setText(value);
        field.setTextSize(16);
        field.setSingleLine(true);
        field.setPadding(dp(12), dp(12), dp(12), dp(12));
        field.setBackgroundResource(R.drawable.edittext_rounded);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(12);
        parent.addView(field, params);
        return field;
    }

    private CheckBox draftAmenity(LinearLayout parent, String text, boolean checked) {
        CheckBox box = new CheckBox(this);
        box.setText(text);
        box.setChecked(checked);
        parent.addView(box);
        return box;
    }

    private void showDescription() {
        screen = "description";
        View body = page(R.layout.activity_home_description, "Publish demo · 1 of 3 · fictional details only", 0);
        EditText title = body.findViewById(R.id.title);
        EditText description = body.findViewById(R.id.describtion);
        title.setText(session.title); description.setText(session.description);
        title.setSingleLine(true);
        LinearLayout form = (LinearLayout) title.getParent();
        form.setPadding(form.getPaddingLeft(), dp(12), form.getPaddingRight(), dp(90));
        EditText location = draftField(form, "Fictional location", session.location);
        CheckBox wifi = draftAmenity(form, "Wi-Fi", session.wifi);
        CheckBox pool = draftAmenity(form, "Pool", session.pool);
        CheckBox beach = draftAmenity(form, "Beach access", session.beach);
        captureDraft = () -> {
            session.title = title.getText().toString().trim();
            session.location = location.getText().toString().trim();
            session.description = description.getText().toString().trim();
            session.wifi = wifi.isChecked(); session.pool = pool.isChecked(); session.beach = beach.isChecked();
        };
        back(body, () -> { captureDraft.run(); showExplore(); });
        body.findViewById(R.id.next).setOnClickListener(v -> {
            captureDraft.run();
            if (session.title.isEmpty()) { title.setError("Enter a property name"); title.requestFocus(); return; }
            if (session.description.isEmpty()) { description.setError("Enter a description"); description.requestFocus(); return; }
            if (session.location.isEmpty()) { location.setError("Enter a fictional location"); location.requestFocus(); return; }
            showPrice();
        });
    }

    private double weekday() {
        try { return Double.parseDouble(session.weekday); } catch (NumberFormatException error) { return 0; }
    }
    private double weekend() { return Math.round(weekday() * (1 + session.weekendPremium / 100.0) * 100) / 100.0; }

    private void showPrice() {
        screen = "price";
        View body = page(R.layout.activity_home_price, "Publish demo · 2 of 3 · no payment", 0);
        EditText price = body.findViewById(R.id.weekdayPrice);
        price.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        price.setText(session.weekday);
        SeekBar premium = body.findViewById(R.id.seekBar);
        premium.setProgress(session.weekendPremium);
        captureDraft = () -> { session.weekday = price.getText().toString().trim(); session.weekendPremium = premium.getProgress(); };
        Runnable update = () -> {
            captureDraft.run();
            text(body, R.id.percent, " " + session.weekendPremium + "%");
            text(body, R.id.weekendPrice, weekday() > 0 && Double.isFinite(weekday()) ? String.format(Locale.US, "₪%.2f", weekend()) : "—");
        };
        watch(price, update);
        premium.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean user) { update.run(); }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        update.run();
        back(body, () -> { captureDraft.run(); showDescription(); });
        body.findViewById(R.id.next).setOnClickListener(v -> {
            captureDraft.run();
            if (!Double.isFinite(weekday()) || weekday() <= 0 || weekday() > 1000000) { price.setError("Enter a positive price up to ₪1,000,000"); price.requestFocus(); return; }
            showReview();
        });
    }

    private void showReview() {
        screen = "review";
        View body = page(R.layout.activity_home_review, "Publish demo · 3 of 3 · local listing only", 0);
        back(body, this::showPrice);
        propertyImage(body, "new");
        text(body, R.id.houseName, session.title);
        text(body, R.id.price, String.format(Locale.US, "₪%.0f / ₪%.0f", weekday(), weekend()));
        text(body, R.id.firstName, "Hosted by Demo Host");
        ((ImageView) body.findViewById(R.id.profile_image)).setImageResource(R.drawable.logo_profile);
        text(body, R.id.rooms, "No property photo added · local demo");
        text(body, R.id.describtion, session.description);
        text(body, R.id.location, session.location);
        populateAmenities(body, session.wifi, session.pool, session.beach);
        Button publish = body.findViewById(R.id.next);
        publish.setText("Save and publish locally");
        publish.setOnClickListener(v -> {
            try {
                session.catalog.add(session.title, session.location, session.description, weekday(), weekend(), session.wifi, session.pool, session.beach);
                session.query = session.title;
                session.category = 0;
                session.resetDraft();
                Toast.makeText(this, "Demo property published locally", Toast.LENGTH_SHORT).show();
                showExplore();
            } catch (IllegalArgumentException exception) { Toast.makeText(this, exception.getMessage(), Toast.LENGTH_LONG).show(); }
        });
    }

    private void leaveChat() { if (chatFromDetail && detail != null) showDetail(detail); else showExplore(); }

    private void showChat() {
        screen = "chat";
        View body = page(R.layout.activity_chat, "SIMULATED REPLIES · no messages are sent", chatFromDetail ? 0 : R.id.messages);
        back(body, this::leaveChat);
        text(body, R.id.name, "Demo Host");
        ((ImageView) body.findViewById(R.id.profile_image)).setImageResource(R.drawable.logo_profile);
        body.findViewById(R.id.telephone).setVisibility(View.GONE);
        View profile = body.findViewById(R.id.profile);
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) profile.getLayoutParams();
        margins.topMargin = dp(12); profile.setLayoutParams(margins);
        RecyclerView messages = body.findViewById(R.id.chatRecyclerView);
        LinearLayoutManager manager = new LinearLayoutManager(this);
        manager.setStackFromEnd(true); messages.setLayoutManager(manager);
        MessageAdapter adapter = new MessageAdapter(); messages.setAdapter(adapter);
        EditText input = body.findViewById(R.id.messageInput);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);
        Runnable send = () -> {
            List<ChatMessage> added = session.conversation.send(input.getText().toString());
            if (added.isEmpty()) { input.requestFocus(); input.setError("Type a demo message"); return; }
            input.setError(null); input.setText("");
            adapter.notifyItemRangeInserted(adapter.getItemCount() - added.size(), added.size());
            messages.scrollToPosition(adapter.getItemCount() - 1);
        };
        body.findViewById(R.id.sendButton).setOnClickListener(v -> send.run());
        input.setOnEditorActionListener((v, action, event) -> { send.run(); return true; });
        if (adapter.getItemCount() > 0) messages.scrollToPosition(adapter.getItemCount() - 1);
    }

    private final class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.Bubble> {
        final class Bubble extends RecyclerView.ViewHolder { Bubble(View view) { super(view); } }
        @Override public int getItemViewType(int position) {
            return "demo-guest".equals(session.conversation.messages().get(position).getSenderId()) ? 1 : 0;
        }
        @Override public Bubble onCreateViewHolder(ViewGroup parent, int type) {
            return new Bubble(getLayoutInflater().inflate(type == 1 ? R.layout.item_message_sent : R.layout.item_message_received, parent, false));
        }
        @Override public void onBindViewHolder(Bubble holder, int position) {
            text(holder.itemView, R.id.textMessage, session.conversation.messages().get(position).getMessage());
        }
        @Override public int getItemCount() { return session.conversation.messages().size(); }
    }

    @Override public void onBackPressed() {
        switch (screen) {
            case "detail": exitDetail(); break;
            case "wishlist": showExplore(); break;
            case "description": captureDraft.run(); showExplore(); break;
            case "price": captureDraft.run(); showDescription(); break;
            case "review": showPrice(); break;
            case "chat": leaveChat(); break;
            default: super.onBackPressed();
        }
    }
}
