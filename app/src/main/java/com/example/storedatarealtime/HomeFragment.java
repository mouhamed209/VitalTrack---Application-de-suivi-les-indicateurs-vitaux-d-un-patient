package com.example.storedatarealtime;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

public class HomeFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Find the categories and set the click listeners
        LinearLayout category1 = view.findViewById(R.id.category1Layout);
        LinearLayout category2 = view.findViewById(R.id.category2Layout);
        LinearLayout category3 = view.findViewById(R.id.category3Layout);

        View.OnClickListener navigateToMainActivity1 = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), MainActivity1.class);
                startActivity(intent);
            }
        };

        category1.setOnClickListener(navigateToMainActivity1);
        category2.setOnClickListener(navigateToMainActivity1);
        category3.setOnClickListener(navigateToMainActivity1);

        // Find the doctor cards and set the click listeners
        View doctorCard1 = view.findViewById(R.id.constraintLayout2);
        View doctorCard2 = view.findViewById(R.id.constraintLayout3);
        View doctorCard3 = view.findViewById(R.id.constraintLayout4);

        View.OnClickListener navigateToConsultDoctor = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ConsultDoctor.class);
                startActivity(intent);
            }
        };

        doctorCard1.setOnClickListener(navigateToConsultDoctor);
        doctorCard2.setOnClickListener(navigateToConsultDoctor);
        doctorCard3.setOnClickListener(navigateToConsultDoctor);

        return view;
    }
}
