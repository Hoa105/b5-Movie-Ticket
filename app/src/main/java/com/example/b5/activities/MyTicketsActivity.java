package com.example.b5.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.b5.R;
import com.example.b5.adapters.TicketAdapter;
import com.example.b5.models.Ticket;
import com.example.b5.repositories.AuthRepository;
import com.example.b5.repositories.TicketRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * MyTicketsActivity - màn hình hiển thị danh sách vé đã đặt của user
 */
public class MyTicketsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TicketAdapter adapter;
    private List<Ticket> ticketList;
    private ProgressBar progressBar;
    private View layoutEmpty; // LinearLayout empty state

    private TicketRepository ticketRepository;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tickets);

        ticketRepository = new TicketRepository();
        authRepository = new AuthRepository();

        initViews();
        loadMyTickets();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.my_tickets));
        }

        recyclerView = findViewById(R.id.recycler_tickets);
        progressBar = findViewById(R.id.progress_bar);
        layoutEmpty = findViewById(R.id.layout_empty);

        ticketList = new ArrayList<>();
        adapter = new TicketAdapter(this, ticketList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadMyTickets() {
        if (!authRepository.isLoggedIn()) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = authRepository.getCurrentUser().getUid();
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        ticketRepository.getMyTickets(userId, new TicketRepository.OnTicketsListener() {
            @Override
            public void onSuccess(List<Ticket> tickets) {
                progressBar.setVisibility(View.GONE);
                ticketList.clear();
                ticketList.addAll(tickets);
                adapter.notifyDataSetChanged();

                if (tickets.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MyTicketsActivity.this,
                        "Lỗi tải vé: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
