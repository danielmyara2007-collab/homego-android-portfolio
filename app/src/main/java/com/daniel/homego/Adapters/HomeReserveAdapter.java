package com.daniel.homego.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.daniel.homego.Firebase.Reservation;
import com.daniel.homego.Home.PaymentSuccess;
import com.daniel.homego.Firebase.HomeRealtime.Home;
import com.daniel.homego.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeReserveAdapter extends RecyclerView.Adapter<HomeReserveAdapter.HomeReserveViewHolder> {
    private Context context;
    private List<Home> homeList;
    private Map<String, Reservation> reservationMap;
    private int weekdays, weekend;
    private double totalShekels, weekdayPrice, weekendPrice;
    private Reservation reservation;
    private Calendar startCal, endCal;


    public HomeReserveAdapter(Context context, List<Home> homeList, Map<String, Reservation> reservationMap) {
        this.context = context;
        this.homeList = homeList;
        this.reservationMap = reservationMap;
    }

    @NonNull
    @Override
    public HomeReserveViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_home_resevertion, parent, false);
        return new HomeReserveViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull HomeReserveViewHolder holder, int position) {
        Home home = homeList.get(position);
        Reservation reservation = reservationMap.get(home.gethId());

        holder.nameTextView.setText(home.getTitle());
        holder.locationTextView.setText(home.getAddress());

        weekdayPrice = home.getWeekdayPrice();
        weekendPrice = home.getWeekendPrice();

        if (reservation != null) {
            Calendar localStartCal = stringToCalendar(reservation.getStartCalendar());
            Calendar localEndCal = stringToCalendar(reservation.getEndCalendar());

            String start = localStartCal.get(Calendar.DAY_OF_MONTH) + "/" +
                    (localStartCal.get(Calendar.MONTH) + 1) + "/" +
                    localStartCal.get(Calendar.YEAR);

            String end = localEndCal.get(Calendar.DAY_OF_MONTH) + "/" +
                    (localEndCal.get(Calendar.MONTH) + 1) + "/" +
                    localEndCal.get(Calendar.YEAR);

            holder.dateTextView.setText(start + " to " + end);
            holder.restTextView.setText(getTimeStatus(localStartCal, localEndCal));

            double price = calculateWeekdaysAndWeekends(localStartCal, localEndCal);
            holder.priceTextView.setText(String.format("₪%.0f", price));

            holder.itemView.setOnClickListener(v -> {
                double priceClicked = calculateWeekdaysAndWeekends(localStartCal, localEndCal);
                String finalPrice = String.format("₪%.0f", priceClicked);

                Intent intent = new Intent(context, PaymentSuccess.class);
                intent.putExtra("hId", home.gethId());
                intent.putExtra("house_name", home.getTitle());
                intent.putExtra("startCalendar", start);
                intent.putExtra("endCalendar", end);
                intent.putExtra("final_price", finalPrice);
                intent.putExtra("text", getTimeStatus(localStartCal, localEndCal));
                context.startActivity(intent);
            });

        } else {
            holder.dateTextView.setText("");
            holder.priceTextView.setText("");
            holder.restTextView.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return homeList.size();
    }

    public static class HomeReserveViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, priceTextView, locationTextView, dateTextView, restTextView;

        public HomeReserveViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textName);
            priceTextView = itemView.findViewById(R.id.textPrice);
            locationTextView = itemView.findViewById(R.id.textLocation);
            dateTextView = itemView.findViewById(R.id.textDate);
            restTextView = itemView.findViewById(R.id.textDateRest);
        }
    }

    public static Calendar stringToCalendar(String dateString) {
        Calendar calendar = Calendar.getInstance();
        try {
            SimpleDateFormat format = new SimpleDateFormat("d/M/yyyy", Locale.getDefault()); // ← Updated format
            Date date = format.parse(dateString);
            if (date != null) {
                calendar.setTime(date);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return calendar;
    }

    public static String getTimeStatus(Calendar startDate, Calendar endDate) {
        Calendar now = Calendar.getInstance();

        if (now.before(startDate)) {
            long diffMillis = startDate.getTimeInMillis() - now.getTimeInMillis();
            long daysLeft = diffMillis / (1000 * 60 * 60 * 24);
            return "Starts in " + daysLeft + " days";
        } else if (now.after(endDate)) {
            long diffMillis = now.getTimeInMillis() - endDate.getTimeInMillis();
            long daysAgo = diffMillis / (1000 * 60 * 60 * 24);
            return "Ended " + daysAgo + " days ago";
        } else {
            return "Happening now";
        }
    }


    private double calculateWeekdaysAndWeekends(Calendar startDate, Calendar endDate) {
        weekdays = 0;
        weekend = 0;

        Calendar current = (Calendar) startDate.clone();

        while (!current.after(endDate)) {
            int dayOfWeek = current.get(Calendar.DAY_OF_WEEK);

            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                weekend++;
            } else {
                weekdays++;
            }

            current.add(Calendar.DAY_OF_MONTH, 1);
        }

        totalShekels = (weekdays * weekdayPrice) + (weekend * weekendPrice);

        return totalShekels * 1.1;
    }
}