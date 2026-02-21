package com.example.greenpay.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.greenpay.R
import com.example.greenpay.databinding.FragmentProfileBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.fetchUserData()

        viewModel.userData.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.etName.setText(user.name)
                binding.etPhone.setText(user.phone)
                binding.tvEmail.text = user.email
                
                if (user.name.isNotEmpty()) {
                    binding.tvProfilePicLetter.text = user.name.substring(0, 1).uppercase()
                }
            }
        }

        binding.btnUpdate.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            
            if (name.isNotEmpty()) {
                viewModel.updateProfile(name, phone)
            } else {
                Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLogout.setOnClickListener {
            performLogout()
        }

        viewModel.opStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                is DashboardViewModel.OpStatus.Loading -> {
                    binding.btnUpdate.isEnabled = false
                }
                is DashboardViewModel.OpStatus.Success -> {
                    binding.btnUpdate.isEnabled = true
                    Toast.makeText(requireContext(), status.message, Toast.LENGTH_SHORT).show()
                }
                is DashboardViewModel.OpStatus.Error -> {
                    binding.btnUpdate.isEnabled = true
                    Toast.makeText(requireContext(), status.message, Toast.LENGTH_LONG).show()
                }
                else -> {
                    binding.btnUpdate.isEnabled = true
                }
            }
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