package com.example.greenpay.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.greenpay.R
import com.example.greenpay.databinding.FragmentOnboardingBinding
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val onboardingItems = listOf(
            OnboardingItem(
                "Why use GreenBin?",
                "Help reduce plastic waste in our oceans and land. Every bottle you recycle matters for a greener future.",
                R.drawable.ic_onboarding_eco
            ),
            OnboardingItem(
                "How to use?",
                "Simply drop your plastic waste into the nearest GreenBin and wait for the code to appear on the screen.",
                R.drawable.ic_onboarding_bin
            ),
            OnboardingItem(
                "Earn Rewards",
                "Scan the QR or enter the code to earn points. Redeem them for UPI cash, coupons, and more!",
                R.drawable.ic_onboarding_rewards
            )
        )

        val adapter = OnboardingAdapter(onboardingItems)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()

        binding.btnGetStarted.setOnClickListener {
            findNavController().navigate(R.id.action_onboarding_to_login)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}