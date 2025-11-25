package com.example.movieapplication.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.movieapplication.AuthState
import com.example.movieapplication.R
import com.example.movieapplication.databinding.FragmentSignUpBinding
import com.example.movieapplication.ui.activity.MovieActivity
import com.example.movieapplication.viewModel.UserViewModel
import com.example.movieapplication.viewModel.UserViewModelFactory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class SignUpFragment : Fragment(R.layout.fragment_sign_up) {
    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private val viewModel : UserViewModel by activityViewModels(){
        UserViewModelFactory(auth)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.signUpButton.isEnabled = binding.checkBox.isChecked
        binding.signUpButton.alpha = if (binding.checkBox.isChecked) 1f else 0.5f

        binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
            binding.signUpButton.isEnabled = isChecked
            binding.signUpButton.alpha = if (isChecked) 1f else 0.5f
        }


        binding.signUpButton.setOnClickListener {
            val fullName = binding.fullNameEditTextSignUp.text.toString().trim()
            val email = binding.emailEditTextSignUp.text.toString().trim()
            val password = binding.passwordEditTextSignUp.text.toString().trim()
            val rePassword = binding.rePasswordEditTextSignUp.text.toString().trim()
            viewModel.handleSignUp(fullName, email, password, rePassword)

            }
        viewModel.usersUp.observe(viewLifecycleOwner){ result->
            when(result) {
                is AuthState.Success<*> -> {
                    binding.progressBar.visibility = View.GONE
                    val intent = Intent(requireActivity(), MovieActivity::class.java)
                    startActivity(intent)
                }

                is AuthState.Error<*> -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireActivity(),result.error, Toast.LENGTH_LONG).show()
                }

                is AuthState.Loading<*> -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
            }


        }



    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}