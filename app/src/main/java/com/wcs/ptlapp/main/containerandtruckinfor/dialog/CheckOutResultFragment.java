package com.wcs.ptlapp.main.containerandtruckinfor.dialog;

import android.os.Bundle;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.wcs.ptlapp.main.containerandtruckinfor.CarCheckOutAdapter;
import com.wcs.ptlapp.main.containerandtruckinfor.model.CarNumber;
import com.wcs.ptlapp.utilities.Utilities;
import com.wcs.wcs.databinding.FragmentCheckOutResultBinding;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CheckOutResultFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CheckOutResultFragment extends DialogFragment {

    private FragmentCheckOutResultBinding binding;

    private static final String ARG_PARAM1 = "param1";


    private List<CarNumber> mParam1 = new ArrayList<>();

    public CheckOutResultFragment() {
        // Required empty public constructor
    }

    @Override
    public void onStart() {
        super.onStart();
        Utilities.DialogFullscreen(CheckOutResultFragment.this, true);
    }


    public static CheckOutResultFragment newInstance(ArrayList<CarNumber> list) {
        CheckOutResultFragment fragment = new CheckOutResultFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PARAM1, list);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = (List<CarNumber>) getArguments().getSerializable(ARG_PARAM1);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentCheckOutResultBinding.inflate(LayoutInflater.from(getContext()));
        View view = binding.getRoot();

        CarCheckOutAdapter adapter = new CarCheckOutAdapter(getContext(),  mParam1);
        binding.lvCheckOutDialog.setAdapter(adapter);
        binding.tvResultDialog.setText("Danh Sách Xe Ra \n" + mParam1.get(0).getOrderNumber());
        return view;
    }
}