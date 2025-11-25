package com.example.movieapplication.ui.fragment

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.movieapplication.AuthState
import com.example.movieapplication.R
import com.example.movieapplication.databinding.FragmentSignInBinding
import com.example.movieapplication.ui.activity.MovieActivity
import com.example.movieapplication.viewModel.UserViewModel
import com.example.movieapplication.viewModel.UserViewModelFactory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class SignInFragment : Fragment(R.layout.fragment_sign_in) {
    private var _binding: FragmentSignInBinding? = null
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
        _binding = FragmentSignInBinding.inflate(inflater, container, false)
        return binding.root
    }
    @SuppressLint("CommitPrefEdits")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPreferences = requireActivity().getSharedPreferences("State", Context.MODE_PRIVATE )
        val editor = sharedPreferences.edit()
        val state = sharedPreferences.getString("state","")
        if(state == "true" && auth.currentUser!=null){
            val intent = Intent(requireActivity(), MovieActivity::class.java)
            startActivity(intent)
        }

        binding.checkBoxRemember.setOnCheckedChangeListener { _ , isChecked->
            if(isChecked){
                editor.putString("state","true")
                    .apply()

            } else{
                editor.putString("state","false")
                    .apply()

            }
        }

        binding.goSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_signInFragment_to_signUpFragment)
        }
        binding.signIn.setOnClickListener {
            val email = binding.emailEditTextSignIn.text.toString().trim()
            val password = binding.passwordEditTextSignIn.text.toString().trim()
            viewModel.handleSignIn(email, password)
        }
        viewModel.usersIn.observe(viewLifecycleOwner){ result->
            when(result) {
                is AuthState.Success<*> -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireActivity(),"Sign in successfully))", Toast.LENGTH_SHORT).show()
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