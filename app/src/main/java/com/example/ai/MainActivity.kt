package com.example.ai
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.consumeWindowInsets
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.imePadding
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.text.KeyboardActions
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material3.Button
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.collectAsState
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.input.ImeAction
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.ai.ui.theme.AITheme
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContent {
//            AITheme {
//                Scaffold(
//                    modifier = Modifier.fillMaxSize(),
//                ) { innerPadding ->
//                    MainScreen(
//                        modifier = Modifier
//                            .padding(innerPadding)
//                            .consumeWindowInsets(innerPadding)
//                            .imePadding()
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun MainScreen(
//    modifier: Modifier = Modifier,
//    viewModel: MainViewModel = viewModel()
//) {
//    val state = viewModel.state.collectAsState().value
//    val scrollState = rememberScrollState()
//
//    Column(
//        modifier = modifier
//            .fillMaxSize()
//            .padding(16.dp)
//    ) {
//        Column(
//            modifier = Modifier
//                .weight(1f)
//                .fillMaxWidth()
//                .verticalScroll(scrollState)
//        ) {
//            Text(
//                modifier = Modifier.padding(vertical = 16.dp),
//                text = state.response,
//            )
//        }
//
//        OutlinedTextField(
//            value = state.userMessage,
//            onValueChange = { viewModel.onInputChanged(it) },
//            modifier = Modifier.fillMaxWidth(),
//            label = { Text(stringResource(R.string.hint)) },
//            keyboardOptions = KeyboardOptions.Default.copy(
//                imeAction = ImeAction.Done
//            ),
//            keyboardActions = KeyboardActions(
//                onDone = {
//                    viewModel.onSendTapped()
//                }
//            )
//        )
//
//        Button(
//            onClick = {
//                viewModel.onSendTapped()
//            },
//            enabled = !state.isResponseLoading,
//            modifier = Modifier
//                .padding(top = 16.dp)
//                .align(Alignment.End)
//        ) {
//            if (state.isResponseLoading) {
//                CircularProgressIndicator(
//                    modifier = Modifier.size(24.dp),
//                    strokeWidth = 2.dp
//                )
//            } else {
//                Text(stringResource(R.string.send))
//            }
//        }
//    }
//}
//
//
//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun GreetingPreview() {
//    AITheme {
//        MainScreen()
//    }
//}




import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Screen()
                }
            }
        }
    }
}

@Composable
fun Screen(vm: MainViewModel = viewModel()) {
    val s = vm.state.collectAsState().value

    Column(modifier = Modifier.fillMaxSize()) {

        LazyColumn(modifier = Modifier.weight(1f)) {

            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Tricky 5",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Enter a topic → 5 devilishly clever questions", fontSize = 16.sp)

                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = s.topic,
                        onValueChange = vm::onTopicChanged,
                        label = { Text("Topic") },
                        placeholder = { Text("e.g. Australia, Marvel, Human Body") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = vm::generate,
                        enabled = s.topic.isNotBlank() && !s.isLoading,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        if (s.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Cooking evil questions…")
                        } else {
                            Text("Generate 5 Tricky Questions", fontSize = 18.sp)
                        }
                    }
                }
            }

            itemsIndexed(s.questions) { i, qa ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable { vm.toggle(i) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Question ${i + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(qa.question, fontSize = 18.sp, lineHeight = 26.sp)

                        AnimatedVisibility(qa.isExpanded) {
                            Column {
                                Spacer(Modifier.height(12.dp))
                                Divider()
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Answer: ", fontWeight = FontWeight.Bold)
                                    Text(
                                        qa.answer,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (s.questions.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = vm::generate,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("New Topic → New Evil Questions")
            }
        }
    }
}