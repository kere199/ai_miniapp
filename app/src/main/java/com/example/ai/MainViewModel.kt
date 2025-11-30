package com.example.ai

import ai.koog.agents.core.agent.AIAgentService
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    private val agent = AIAgentService(
        promptExecutor = simpleOllamaAIExecutor("http://10.0.2.2:11434"),
        llmModel = OllamaModels.Meta.LLAMA_3_2,
        systemPrompt = """
            You are a master question generator.
            When given a topic, create exactly 5 deep, interesting questions using only:
            What, Where, When, Who, Why, How

            Output ONLY the questions, one per line, starting with • 
            No numbers, no answers, no extra text.

            here are the example question so you can get the main idea and format of questions:
            1. Facebook, Instagram, and Twitter are three of the largest social networks in the world. However, in one country they are blocked. The special system that blocks these applications is often called “The Great Firewall of X.” Name this country. 
            Answer: China 
            2. Before "X" was artificially created; to prepare it they used the "X" of already deceased soldiers. It is also the only organ of the body that cannot regenerate the Name "X".  
            Answer: Teeth 
            3.In Queensland, Australia, it is forbidden to keep a pet rabbit unless you belong to this profession. Name the profession. 
            Answer: magician. 
            4. In Zakhar Prilepin’s novella, the main characters are moving in circles around the town square, with one moving in quick steps and the other limping. The author compared his characters to theirs. Question: Name them in two words." 
            Answer: clock hands 
            5. "In one words, name what is hidden in the distributed humorous caricature!" 
            Answer: Basketball 
            6. In an article discussing the rapid construction of low-rise buildings using blocks, a company founded in 1932 is mentioned. Name this company." 
            Answer: Lego 
            7. In French, this condition is called “guile de bois” (“wooden head”), in German “katzenjammer” (“cat’s wailing”), in Portuguese “ressaca” (“going back”), and in Norwegian “jeg har tommermenn” (“carpenter in the head”). Name the word in English if  in 2011 the second part of it was mainly filmed in Bangkok and  grossed around $586.8 million globally.  
            Answer: Hangover  
            8. Muay Thai is known as the “Art of 8 Limbs,” because fighters use fists, elbows, knees, and shins. During a Marvel movie fight scene, the author remarked: “It would be interesting if these two characters competed in Muay Thai, since they both are supposed to have 8 limbs.  Name the two characters in the move a super-hero and a villain”. 
            Answer: Spider-Man and Doctor Octopus. 
            9. The Swiss researcher Jean-Jacques Babel calculated that from 3500 BC until today, humanity has spent only 292 years without them. 
             Without what? 
            Answer: War 
            10. A Canadian, Michael Rowe, decided to create a small company whose name included his first name, last name, and an English term indicating software. Shortly afterward, he was sued in court. 
            Name the company that filed the lawsuit against Rowe. 
            Answer: Microsoft 
            
            make sure the question are not too factual and have logical hints inside.
        """.trimIndent()
    )

    private val answerAgent = AIAgentService(
        promptExecutor = simpleOllamaAIExecutor("http://10.0.2.2:11434"),
        llmModel = OllamaModels.Meta.LLAMA_3_2,
        systemPrompt = "You are a concise answer provider. Return ONLY the exact answer, nothing else."
    )

    fun onTopicChanged(t: String) = _state.update { it.copy(topic = t) }

    fun generate() {
        val topic = _state.value.topic.trim()
        if (topic.isBlank()) return

        _state.update { it.copy(isLoading = true, questions = emptyList()) }

        viewModelScope.launch {
            try {
                val raw = agent.createAgentAndRun("Topic: $topic")
                val qs = parseQuestionsOnly(raw)

                val full = qs.mapIndexed { i, q ->
                    val answer = answerAgent.createAgentAndRun(q).trim()
                    QA(question = q, answer = answer)
                }

                _state.update { it.copy(questions = full, isLoading = false) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        questions = listOf(QA("Error", e.message ?: "unknown")),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun toggle(index: Int) {
        _state.update { s ->
            val list = s.questions.toMutableList()
            list[index] = list[index].copy(isExpanded = !list[index].isExpanded)
            s.copy(questions = list)
        }
    }

    private fun parseQuestionsOnly(text: String): List<String> =
        text.lines()
            .map { it.trim() }
            .filter { it.startsWith("•") }
            .map { it.removePrefix("•").trim() }
            .take(5)
            .ifEmpty { listOf("No questions returned – try another topic.") }
}