package com.example.greenpay.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.greenpay.R
import com.example.greenpay.databinding.FragmentDepositBinding
import com.google.android.material.snackbar.Snackbar

class DepositFragment : Fragment() {

    private var _binding: FragmentDepositBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDepositBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val wasteTypes = arrayOf("Plastic Bottle", "Aluminum Can", "Paper", "Other")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, wasteTypes)
        binding.spinnerWasteType.setAdapter(adapter)

        binding.btnSimulate.setOnClickListener {
            val type = binding.spinnerWasteType.text.toString()
            if (type.isNotEmpty()) {
                viewModel.simulateDeposit(type)
            } else {
                Snackbar.make(binding.root, "Please select waste type", Snackbar.LENGTH_SHORT).show()
            }
        }

        viewModel.opStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                is DashboardViewModel.OpStatus.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSimulate.isEnabled = false
                }
                is DashboardViewModel.OpStatus.Success -> {
                    if (status.message == "Code generated") {
                        binding.progressBar.visibility = View.GONE
                        viewModel.resetOpStatus() // Important: Reset so we don't loop back
                        findNavController().navigate(R.id.action_deposit_to_rewardCode)
                    }
                }
                is DashboardViewModel.OpStatus.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSimulate.isEnabled = true
                    Snackbar.make(binding.root, status.message, Snackbar.LENGTH_LONG).show()
                }
                else -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSimulate.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}