package com.example.greenpay.ui.dashboard

import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.greenpay.databinding.FragmentRewardCodeBinding

class RewardCodeFragment : Fragment() {

    private var _binding: FragmentRewardCodeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRewardCodeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.generatedCode.observe(viewLifecycleOwner) { rewardCode ->
            if (rewardCode != null) {
                binding.tvCode.text = rewardCode.code
            }
        }

        binding.btnCopy.setOnClickListener {
            val code = binding.tvCode.text.toString()
            if (code != "------") {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = android.content.ClipData.newPlainText("Reward Code", code)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(requireContext(), "Code copied to clipboard!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnDone.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}