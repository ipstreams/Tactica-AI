package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.ChatMessageEntity
import com.example.data.db.ChatSessionEntity
import com.example.data.model.ManipulationTechnique
import com.example.data.model.ScenarioAnalysis
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainScreen(viewModel)
      }
    }
  }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  
  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .background(DarkBg)
      .windowInsetsPadding(WindowInsets.safeDrawing),
    bottomBar = {
      BottomNavigator(
        activeTab = activeTab,
        onTabSelected = { viewModel.selectTab(it) }
      )
    }
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(DarkBg)
        .padding(paddingValues)
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        AppNameHeader()
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Active Area Switcher
        Box(modifier = Modifier.weight(1f)) {
          when (activeTab) {
            "Library" -> LibraryContent(viewModel)
            "Chat" -> ChatContent(viewModel)
            "Scenarios" -> ScenariosContent(viewModel)
            "Quiz" -> QuizContent(viewModel)
          }
        }
      }
    }
  }
}

// Custom Sharp Visual Header with blipping indicators
@Composable
fun AppNameHeader() {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .border(1.dp, BorderColor),
    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
    shape = RoundedCornerShape(0.dp) // Brutalist sharp edges
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "MANIPULATION.AI",
          color = PrimaryRose,
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.SansSerif
          ),
          letterSpacing = 1.sp
        )
        Text(
          text = "EDUCATIONAL THREAT CONTROL DATABASE",
          color = TextSecondary,
          style = MaterialTheme.typography.labelSmall,
          fontSize = 9.sp
        )
      }
      
      // Heartbeat pulse indicator
      val infiniteTransition = rememberInfiniteTransition(label = "pulse")
      val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
          animation = tween(1000, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
      )
      
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(RoundedCornerShape(0.dp))
            .background(PrimaryRose.copy(alpha = alpha))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "CORE: LLaMA_3.1_405B",
          color = PrimaryRose,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

// Visual Swiss Bottom Tab Navigation
@Composable
fun BottomNavigator(
  activeTab: String,
  onTabSelected: (String) -> Unit
) {
  val tabs = listOf("Library", "Chat", "Scenarios", "Quiz")
  
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .border(BorderStroke(1.dp, BorderColor))
      .windowInsetsPadding(WindowInsets.navigationBars),
    color = SurfaceDark
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly
    ) {
      tabs.forEach { tab ->
        val isSelected = activeTab == tab
        Box(
          modifier = Modifier
            .weight(1f)
            .height(56.dp)
            .background(if (isSelected) PrimaryRose else SurfaceDark)
            .clickable { onTabSelected(tab) }
            .testTag("tab_$tab"),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val icon = when (tab) {
              "Library" -> Icons.Default.List
              "Chat" -> Icons.Default.Info
              "Scenarios" -> Icons.Default.Star
              else -> Icons.Default.Check
            }
            Icon(
              imageVector = icon,
              contentDescription = tab,
              tint = if (isSelected) Color.Black else TextSecondary,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = tab.uppercase(),
              color = if (isSelected) Color.Black else TextSecondary,
              style = MaterialTheme.typography.labelMedium,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}

// ---------------- LIBRARY CONTENT ----------------
@Composable
fun LibraryContent(viewModel: MainViewModel) {
  val techniques = viewModel.techniques
  val selectedTechnique by viewModel.selectedTechnique.collectAsStateWithLifecycle()
  
  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      item {
        Text(
          text = "COERCIVE PROFILE DIRECTORY",
          color = TextPrimary,
          style = MaterialTheme.typography.titleMedium,
          fontFamily = FontFamily.Monospace,
          modifier = Modifier.padding(vertical = 8.dp)
        )
      }
      
      items(techniques) { technique ->
        TechniqueCard(
          technique = technique,
          onClick = { viewModel.selectTechnique(technique) }
        )
      }
    }
    
    // Detailed Full View Sliding Overlay
    AnimatedVisibility(
      visible = selectedTechnique != null,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it })
    ) {
      selectedTechnique?.let { technique ->
        TechniqueDetailOverlay(
          technique = technique,
          onClose = { viewModel.selectTechnique(null) }
        )
      }
    }
  }
}

@Composable
fun TechniqueCard(
  technique: ManipulationTechnique,
  onClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, BorderColor)
      .clickable { onClick() }
      .testTag("technique_${technique.name.replace(" ", "_").lowercase()}"),
    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard),
    shape = RoundedCornerShape(0.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = technique.name.uppercase(),
          color = PrimaryRose,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold
        )
        
        SeverityBadge(severity = technique.severity)
      }
      
      Spacer(modifier = Modifier.height(8.dp))
      
      Text(
        text = technique.shortDescription,
        color = TextSecondary,
        style = MaterialTheme.typography.bodyMedium
      )
      
      Spacer(modifier = Modifier.height(12.dp))
      
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "EXPAND INTEL REPORT",
          color = PrimaryRose,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = "Expand",
          tint = PrimaryRose,
          modifier = Modifier.size(12.dp)
        )
      }
    }
  }
}

@Composable
fun SeverityBadge(severity: String) {
  val color = when (severity) {
    "CRITICAL" -> BorderColorActive
    "HIGH" -> AccentRoseLight
    else -> TextSecondary
  }
  
  Box(
    modifier = Modifier
      .border(1.dp, color)
      .background(color.copy(alpha = 0.15f))
      .padding(horizontal = 8.dp, vertical = 2.dp)
  ) {
    Text(
      text = severity,
      color = color,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 8.sp
    )
  }
}

@Composable
fun TechniqueDetailOverlay(
  technique: ManipulationTechnique,
  onClose: () -> Unit
) {
  Surface(
    modifier = Modifier
      .fillMaxSize()
      .border(1.dp, BorderColorActive),
    color = DarkBg
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "PSYCHOLOGICAL DECRYPTION",
            color = PrimaryRose,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = technique.name.uppercase(),
            color = TextPrimary,
            style = MaterialTheme.typography.displayLarge,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
          )
        }
        
        Box(
          modifier = Modifier
            .size(36.dp)
            .border(1.dp, BorderColor)
            .clickable { onClose() }
            .testTag("close_tech_overlay"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = TextPrimary,
            modifier = Modifier.size(18.dp)
          )
        }
      }
      
      Spacer(modifier = Modifier.height(16.dp))
      
      Divider(color = BorderColor)
      
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .padding(vertical = 12.dp)
      ) {
        item {
          Text(
            text = "OPERATIONAL STRATEGY",
            color = PrimaryRose,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
          )
          Text(
            text = technique.detailedDescription,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 22.sp
          )
          
          Spacer(modifier = Modifier.height(20.dp))
        }
        
        item {
          Text(
            text = "COGNITIVE VULNERABILITIES & TRIGGERS",
            color = PrimaryRose,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            technique.psychologicalTriggers.forEach { trigger ->
              Box(
                modifier = Modifier
                  .border(1.dp, BorderColor)
                  .background(SurfaceDarkCard)
                  .padding(8.dp)
              ) {
                Text(
                  text = trigger.uppercase(),
                  color = TextSecondary,
                  style = MaterialTheme.typography.labelSmall,
                  fontSize = 9.sp
                )
              }
            }
          }
          
          Spacer(modifier = Modifier.height(24.dp))
        }
        
        item {
          Text(
            text = "SYSTEM DEFENSES (COUNTERMEASURES)",
            color = PrimaryRose,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
          )
          
          technique.countermeasures.forEachIndexed { i, measure ->
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .border(1.dp, BorderColor),
              colors = CardDefaults.cardColors(containerColor = SurfaceDark),
              shape = RoundedCornerShape(0.dp)
            ) {
              Row(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "0${i + 1}",
                  color = PrimaryRose,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(end = 12.dp)
                )
                Text(
                  text = measure,
                  color = TextPrimary,
                  style = MaterialTheme.typography.bodyMedium
                )
              }
            }
          }
        }
      }
      
      Button(
        onClick = onClose,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .border(1.dp, BorderColorActive),
        shape = RoundedCornerShape(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
      ) {
        Text(
          text = "DISMISS DOSSIER",
          color = Color.Black,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

// ---------------- AI CHAT PANEL (LLaMA 3.1 405B WORKSPACE) ----------------
@Composable
fun ChatContent(viewModel: MainViewModel) {
  val sessions by viewModel.sessions.collectAsStateWithLifecycle()
  val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
  val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
  val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
  val activeInput by viewModel.activeInput.collectAsStateWithLifecycle()
  val focusManager = LocalFocusManager.current
  val listState = rememberLazyListState()

  // Auto-scroll when new messages arrive
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Current Active Sessions selection row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "ACTIVE SIMULATIONS",
        color = TextPrimary,
        style = MaterialTheme.typography.labelMedium,
        fontFamily = FontFamily.Monospace
      )
      
      // New Session Spawn Button
      Row(
        modifier = Modifier
          .clickable { viewModel.createNewSession("Case File Thread #${sessions.size + 1}") }
          .testTag("new_simulation_button"),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = "New Session",
          tint = PrimaryRose,
          modifier = Modifier.size(16.dp)
        )
        Text(
          text = "SPAWN DEBATE",
          color = PrimaryRose,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold
        )
      }
    }
    
    Spacer(modifier = Modifier.height(4.dp))

    // Horizontal List of Chat Sessions
    LazyRow(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(sessions) { session ->
        val isActive = session.id == activeSessionId
        Card(
          modifier = Modifier
            .height(38.dp)
            .border(1.dp, if (isActive) BorderColorActive else BorderColor)
            .clickable { viewModel.selectSession(session.id) }
            .testTag("session_${session.id}"),
          colors = CardDefaults.cardColors(
            containerColor = if (isActive) PrimaryRose.copy(alpha = 0.15f) else SurfaceDarkCard
          ),
          shape = RoundedCornerShape(0.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxHeight()
              .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = session.title,
              color = if (isActive) PrimaryRose else TextPrimary,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold
            )
            
            if (sessions.size > 1) {
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Thread",
                tint = if (isActive) PrimaryRose.copy(alpha = 0.8f) else TextSecondary,
                modifier = Modifier
                  .size(14.dp)
                  .clickable { viewModel.deleteSession(session.id) }
                  .testTag("delete_session_${session.id}")
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Messages Stream
    Box(modifier = Modifier.weight(1f)) {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        items(messages) { msg ->
          ChatMessageRow(msg = msg)
        }
        
        if (isGenerating) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                color = PrimaryRose,
                strokeWidth = 1.5.dp
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "LLaMA-3.1-405B is analyzing input...",
                color = PrimaryRose,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace
              )
            }
          }
        }
      }
    }

    // Suggested Questions Carousel
    SuggestedPromptsRow(
      onClickPrompt = { viewModel.updateActiveInput(it) }
    )

    // Form input
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, BorderColor),
      color = SurfaceDark
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        TextField(
          value = activeInput,
          onValueChange = { viewModel.updateActiveInput(it) },
          modifier = Modifier
            .weight(1f)
            .border(1.dp, BorderColor)
            .testTag("chat_input_text_field"),
          colors = TextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = DarkBg,
            unfocusedContainerColor = DarkBg,
            disabledContainerColor = DarkBg,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = PrimaryRose
          ),
          placeholder = {
            Text(
              text = "Input statement or specify scenario...",
              color = TextSecondary,
              style = MaterialTheme.typography.bodyMedium
            )
          },
          keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Send
          ),
          keyboardActions = KeyboardActions(
            onSend = {
              viewModel.sendMessage()
              focusManager.clearFocus()
            }
          ),
          shape = RoundedCornerShape(0.dp)
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Button(
          onClick = {
            viewModel.sendMessage()
            focusManager.clearFocus()
          },
          modifier = Modifier
            .height(52.dp)
            .border(1.dp, BorderColorActive)
            .testTag("chat_send_button"),
          shape = RoundedCornerShape(0.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
        ) {
          Text(text = "SEND ID", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
      }
    }
  }
}

@Composable
fun SuggestedPromptsRow(onClickPrompt: (String) -> Unit) {
  val prompts = listOf(
    "How do I recognize Gaslighting in agreements?",
    "Explain how Anchoring dictates prices.",
    "Draft defense rules for Scarcity panic.",
    "Explain Foot-in-the-Door sales tactics."
  )
  
  LazyRow(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    items(prompts) { prompt ->
      Box(
        modifier = Modifier
          .border(1.dp, BorderColor)
          .background(SurfaceDarkCard)
          .clickable { onClickPrompt(prompt) }
          .padding(horizontal = 10.dp, vertical = 5.dp)
      ) {
        Text(
          text = prompt,
          color = TextSecondary,
          style = MaterialTheme.typography.labelSmall,
          fontSize = 9.sp
        )
      }
    }
  }
}

@Composable
fun ChatMessageRow(msg: ChatMessageEntity) {
  val isUser = msg.role == "user"
  val isModelHighlighted = msg.content.contains("{{") && msg.content.contains("}}")
  
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(0.85f)
        .border(
          1.dp,
          when {
            isUser -> BorderColor
            isModelHighlighted -> BorderColorActive // Highlights manipulation detection in rose accent border
            else -> BorderColor
          }
        )
        .background(if (isUser) SurfaceDark else SurfaceDarkCard)
        .padding(14.dp)
    ) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (isUser) "OPERATOR / VETTING" else "LLaMA-3.1-405B / INTEL",
            color = if (isUser) TextSecondary else PrimaryRose,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
          )
          
          if (!isUser && isModelHighlighted) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .background(PrimaryRose)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "MANIPULATION DETECTED",
                color = PrimaryRose,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold
              )
            }
          }
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        // Fully styled format parse output
        ParsedMessageContent(msg.content)
      }
    }
  }
}

@Composable
fun ParsedMessageContent(content: String) {
  // Split brackets and format nicely
  val annotatedString = remember(content) {
    buildAnnotatedString {
      var currentText = content
      val pattern = "\\{\\{(.*?)\\}\\}".toRegex()
      var lastIndex = 0

      // First implement dynamic highlighter of brackets
      pattern.findAll(currentText).forEach { matchResult ->
        // Prior raw text
        val rawChunk = currentText.substring(lastIndex, matchResult.range.first)
        appendMarkdownText(rawChunk)
        
        // Solid Highlighted Tactic Bracket Label
        withStyle(
          style = SpanStyle(
            color = PrimaryRose,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            background = PrimaryRose.copy(alpha = 0.15f)
          )
        ) {
          append(" [${matchResult.groupValues[1].uppercase()}] ")
        }
        lastIndex = matchResult.range.last + 1
      }
      
      if (lastIndex < currentText.length) {
        appendMarkdownText(currentText.substring(lastIndex))
      }
    }
  }

  Text(
    text = annotatedString,
    color = TextPrimary,
    style = MaterialTheme.typography.bodyLarge,
    fontSize = 13.sp,
    lineHeight = 20.sp
  )
}

// Minimalist markdown parser for Bold items
private fun AnnotatedString.Builder.appendMarkdownText(text: String) {
  var index = 0
  val boldPattern = "\\*\\*(.*?)\\*\\*".toRegex()
  val matches = boldPattern.findAll(text)
  
  for (match in matches) {
    if (match.range.first > index) {
      append(text.substring(index, match.range.first))
    }
    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
      append(match.groupValues[1])
    }
    index = match.range.last + 1
  }
  if (index < text.length) {
    append(text.substring(index))
  }
}


// ---------------- SCENARIOS CONTENT ----------------
@Composable
fun ScenariosContent(viewModel: MainViewModel) {
  val scenarios = viewModel.scenarios
  val selectedScenario by viewModel.selectedScenario.collectAsStateWithLifecycle()
  
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Text(
        text = "FIELD SIMULATION CASE ASSIGNMENTS",
        color = TextPrimary,
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.padding(vertical = 8.dp)
      )
    }
    
    items(scenarios) { scenario ->
      val isExpanded = selectedScenario == scenario
      
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, if (isExpanded) BorderColorActive else BorderColor)
          .clickable {
            if (isExpanded) {
              viewModel.selectScenario(null)
            } else {
              viewModel.selectScenario(scenario)
            }
          }
          .testTag("scenario_${scenario.title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDarkCard)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = scenario.title.uppercase(),
            color = PrimaryRose,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          
          Spacer(modifier = Modifier.height(6.dp))
          
          Text(
            text = scenario.description,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 18.sp
          )
          
          Spacer(modifier = Modifier.height(10.dp))
          
          // Badge list of techniques in scenario
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            scenario.appliedTechniques.forEach { tech ->
              Box(
                modifier = Modifier
                  .border(1.dp, BorderColorActive.copy(alpha = 0.5f))
                  .background(BorderColorActive.copy(alpha = 0.08f))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = tech.uppercase(),
                  color = PrimaryRose,
                  style = MaterialTheme.typography.labelSmall,
                  fontSize = 8.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
          
          // Smooth Expandable Content
          AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
          ) {
            Column(modifier = Modifier.padding(top = 16.dp)) {
              Divider(color = BorderColor)
              
              Spacer(modifier = Modifier.height(12.dp))
              
              Text(
                text = "DETAILED TACTICS BREAKDOWN",
                color = PrimaryRose,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = scenario.tacticsBreakdown,
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 4.dp),
                lineHeight = 18.sp
              )
              
              Spacer(modifier = Modifier.height(14.dp))
              
              Text(
                text = "COUNTER-STRATEGY PROTECTION PLAN",
                color = AccentRoseLight,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
              )
              
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp)
                  .border(1.dp, BorderColorActive)
                  .background(BorderColorActive.copy(alpha = 0.1f))
                  .padding(12.dp)
              ) {
                Text(
                  text = scenario.protectionPlan,
                  color = TextPrimary,
                  style = MaterialTheme.typography.bodyMedium,
                  lineHeight = 18.sp
                )
              }
            }
          }
        }
      }
    }
  }
}


// ---------------- REINFORCEMENT QUIZ SIMULATION ----------------
@Composable
fun QuizContent(viewModel: MainViewModel) {
  val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
  val selectedOptionIndex by viewModel.selectedOptionIndex.collectAsStateWithLifecycle()
  val answered by viewModel.quizAnswered.collectAsStateWithLifecycle()
  val score by viewModel.quizScore.collectAsStateWithLifecycle()
  val finished by viewModel.quizFinished.collectAsStateWithLifecycle()
  
  if (finished) {
    QuizScoreCard(
      score = score,
      totalQuestions = viewModel.quizQuestions.size,
      onRestart = { viewModel.restartQuiz() }
    )
  } else {
    val activeQuestion = viewModel.quizQuestions[currentQuestionIndex]
    
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
          Text(
            text = "TACTICAL THREAT ASSESSMENT",
            color = TextPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontFamily = FontFamily.Monospace
          )
          
          Spacer(modifier = Modifier.height(4.dp))
          
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "SCENARIO: ${currentQuestionIndex + 1} / ${viewModel.quizQuestions.size}",
              color = PrimaryRose,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold
            )
            
            Text(
              text = "SCORE: $score",
              color = AccentRoseLight,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold
            )
          }
          
          LinearProgressIndicator(
            progress = { (currentQuestionIndex + 1).toFloat() / viewModel.quizQuestions.size },
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp)
              .height(4.dp)
              .border(1.dp, BorderColor),
            color = PrimaryRose,
            trackColor = SurfaceDark
          )
        }
      }
      
      item {
        // Question Box
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderColor),
          shape = RoundedCornerShape(0.dp),
          colors = CardDefaults.cardColors(containerColor = SurfaceDark)
        ) {
          Text(
            text = activeQuestion.question,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp),
            lineHeight = 22.sp
          )
        }
      }
      
      // Question answers list
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          activeQuestion.options.forEachIndexed { i, option ->
            val isSelected = selectedOptionIndex == i
            val isCorrect = activeQuestion.correctAnswerIndex == i
            
            val borderStroke = when {
              answered && isCorrect -> BorderStroke(1.dp, Color.Green)
              answered && isSelected && !isCorrect -> BorderStroke(1.dp, PrimaryRose)
              isSelected -> BorderStroke(1.dp, BorderColorActive)
              else -> BorderStroke(1.dp, BorderColor)
            }
            
            val cardColor = when {
              answered && isCorrect -> Color.Green.copy(alpha = 0.08f)
              answered && isSelected && !isCorrect -> PrimaryRose.copy(alpha = 0.08f)
              isSelected -> PrimaryRose.copy(alpha = 0.05f)
              else -> SurfaceDarkCard
            }
            
            val textAccentColor = when {
              answered && isCorrect -> Color.Green
              answered && isSelected && !isCorrect -> PrimaryRose
              else -> TextPrimary
            }

            Card(
              modifier = Modifier
                .fillMaxWidth()
                .border(borderStroke, shape = RoundedCornerShape(0.dp))
                .clickable { viewModel.submitQuizAnswer(i) }
                .testTag("quiz_option_$i"),
              colors = CardDefaults.cardColors(containerColor = cardColor),
              shape = RoundedCornerShape(0.dp)
            ) {
              Row(
                modifier = Modifier
                  .padding(14.dp)
                  .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = option,
                  color = textAccentColor,
                  style = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier.weight(1f)
                )
                
                if (answered) {
                  if (isCorrect) {
                     Icon(
                       imageVector = Icons.Default.Check,
                       contentDescription = "Correct",
                       tint = Color.Green,
                       modifier = Modifier.size(16.dp)
                     )
                  } else if (isSelected) {
                    Icon(
                      imageVector = Icons.Default.Close,
                      contentDescription = "Wrong",
                      tint = PrimaryRose,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }
      
      // Feedback display block
      if (answered) {
        item {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, BorderColorActive),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "SYSTEM ANALYSIS & DECOMPRESSION",
                color = PrimaryRose,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = activeQuestion.explanation,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 18.sp
              )
              
              Spacer(modifier = Modifier.height(14.dp))
              
              Button(
                onClick = { viewModel.nextQuizQuestion() },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(44.dp)
                  .border(1.dp, BorderColorActive)
                  .testTag("quiz_next_button"),
                shape = RoundedCornerShape(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
              ) {
                Text(
                  text = "ADVANCE EVALUATION >>",
                  color = Color.Black,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.labelMedium
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun QuizScoreCard(
  score: Int,
  totalQuestions: Int,
  onRestart: () -> Unit
) {
  val pct = (score.toFloat() / totalQuestions) * 100
  val (titleRank, description, colorRank) = when {
    pct >= 80 -> Triple("PSYCHOLOGICAL COGNITIVE SENTINEL", "You possess high visual analysis bounds and readily identify influence triggers across all primary directories.", Color.Green)
    pct >= 50 -> Triple("TACTICAL ANALYST APPRENTICE", "You recognize primitive marketing traps and emotional plays, but are still vulnerable to deep micro-task creep and anchoring contrast shifts.", AccentRoseLight)
    else -> Triple("SUSCEPTIBLE NON-COMBATANT", "High vulnerability detected. Exposure to gaslighting logic loops or scarcity queues could result in swift boundary degradation.", PrimaryRose)
  }
  
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(20.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, colorRank),
      shape = RoundedCornerShape(0.dp),
      colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "SIMULATION TERMINATED",
          color = TextSecondary,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
          text = "$score / $totalQuestions",
          color = colorRank,
          style = MaterialTheme.typography.displayLarge,
          fontSize = 54.sp,
          fontWeight = FontWeight.ExtraBold
        )
        Text(
          text = "CORRECT CLASSIFICATIONS ($pct%)",
          color = TextSecondary,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Divider(color = BorderColor)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
          text = "ASSIGNED CLASSIFICATION RANK:",
          color = TextSecondary,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold
        )
        
        Text(
          text = titleRank,
          color = colorRank,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 16.sp,
          modifier = Modifier.padding(vertical = 4.dp)
        )
        
        Text(
          text = description,
          color = TextPrimary,
          style = MaterialTheme.typography.bodyMedium,
          lineHeight = 18.sp,
          modifier = Modifier.padding(top = 4.dp),
          textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
          onClick = onRestart,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(1.dp, BorderColorActive)
            .testTag("quiz_restart_button"),
          shape = RoundedCornerShape(0.dp),
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryRose)
        ) {
          Text(
            text = "RE-ATTEMPT COGNITIVE VETTING",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium
          )
        }
      }
    }
  }
}
