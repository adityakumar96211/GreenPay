package com.example.greenpay.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.greenpay.R
import com.example.greenpay.databinding.FragmentHomeBinding
import com.example.greenpay.QRScanActivity
import com.example.greenpay.RedeemActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.fetchUserData()

        viewModel.userData.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.tvWelcome.text = "Welcome, ${user.name}!"
                binding.tvPoints.text = user.points.toString()
                binding.tvEstimatedValue.text = String.format("≈ ₹ %.2f Estimated Value", user.points / 10.0)
                
                if (user.name.isNotEmpty()) {
                    binding.tvProfileLetter.text = user.name.substring(0, 1).uppercase()
                }
            }
        }

        binding.profileIconContainer.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        binding.cardManualCode.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_enterCode)
        }

        binding.cardScan.setOnClickListener {
            startActivity(Intent(requireActivity(), QRScanActivity::class.java))
        }

        binding.cardRedeem.setOnClickListener {
            startActivity(Intent(requireActivity(), RedeemActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            performLogout()
        }
    }

    private fun performLogout() {
        // Firebase Sign-out
        FirebaseAuth.getInstance().signOut()

        // Google Sign-out (Important: This resets the account picker)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        val googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
        googleSignInClient.signOut().addOnCompleteListener {
            findNavController().navigate(R.id.action_global_loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}