package dev.arkbuilders.rate.feature.quickwidget.presentation

import android.content.Context
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import dev.arkbuilders.rate.core.presentation.CoreRDrawable
import dev.arkbuilders.rate.core.presentation.CoreRString
import dev.arkbuilders.rate.core.presentation.theme.ArkColor
import dev.arkbuilders.rate.feature.quickwidget.R
import dev.arkbuilders.rate.feature.quickwidget.di.QuickWidgetComponentHolder
import dev.arkbuilders.rate.feature.quickwidget.presentation.action.AddNewCalculationAction
import dev.arkbuilders.rate.feature.quickwidget.presentation.action.NextPageAction
import dev.arkbuilders.rate.feature.quickwidget.presentation.action.OpenAppAction
import dev.arkbuilders.rate.feature.quickwidget.presentation.action.PreviousPageAction

private val headerIconModifier = GlanceModifier.size(30.dp).padding(5.dp)

class QuickCalculationsWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val updater = QuickWidgetComponentHolder.provide(context).widgetUpdater()
        val initialState = updater.snapshot()
        provideContent {
            val state by updater.state.collectAsState(initialState)
            val savedId = currentState<Preferences>()[QuickWidgetUpdater.currentGroupIdKey]
            val page = state?.page(savedId)
            if (state != null && savedId != page?.group?.id) {
                LaunchedEffect(savedId, page?.group?.id) {
                    updater.changeGroup(context, id, offset = 0)
                }
            }
            Column(
                modifier =
                    GlanceModifier.fillMaxSize().background(Color.White)
                        .padding(horizontal = 12.dp),
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                ) {
                    Image(
                        modifier =
                            headerIconModifier.clickable(
                                actionRunCallback<AddNewCalculationAction>(),
                            ),
                        provider = ImageProvider(CoreRDrawable.ic_app_logo),
                        contentDescription =
                            context.getString(
                                CoreRString.quick_add_new_calculation,
                            ),
                    )
                    if (page != null && LocalSize.current.width >= 300.dp) {
                        Text(
                            modifier = GlanceModifier.defaultWeight(),
                            text = context.getString(CoreRString.quick_pinned_calculations),
                            style =
                                TextStyle(
                                    color = ColorProvider(ArkColor.TextTertiary),
                                    fontWeight = FontWeight.Medium,
                                ),
                        )
                    } else if (page == null) {
                        Spacer(modifier = GlanceModifier.defaultWeight())
                    }
                    page?.group?.let { group ->
                        Text(
                            modifier = GlanceModifier.defaultWeight(),
                            text = group.name,
                            style =
                                TextStyle(
                                    color = ColorProvider(ArkColor.TextTertiary),
                                    fontWeight = FontWeight.Medium,
                                ),
                        )
                        Image(
                            modifier =
                                headerIconModifier.clickable(
                                    actionRunCallback<PreviousPageAction>(),
                                ),
                            provider = ImageProvider(CoreRDrawable.ic_chevron_left),
                            contentDescription = context.getString(CoreRString.back),
                        )

                        Image(
                            modifier =
                                headerIconModifier.clickable(
                                    actionRunCallback<NextPageAction>(),
                                ),
                            provider = ImageProvider(CoreRDrawable.ic_chevron_right),
                            contentDescription = context.getString(CoreRString.next),
                        )
                    }
                    Image(
                        modifier =
                            headerIconModifier.clickable(
                                actionRunCallback<AddNewCalculationAction>(),
                            ),
                        provider = ImageProvider(CoreRDrawable.ic_add_circle),
                        contentDescription =
                            context.getString(
                                CoreRString.quick_add_new_calculation,
                            ),
                    )
                    Image(
                        modifier = headerIconModifier.clickable(actionRunCallback<OpenAppAction>()),
                        provider = ImageProvider(R.drawable.ic_arrow_up_right),
                        contentDescription = context.getString(CoreRString.quick_open_app),
                    )
                }
                if (state?.hasPinnedCalculations == false) {
                    Box(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = context.getString(CoreRString.quick_no_pinned_calculations),
                            style =
                                TextStyle(
                                    color = ColorProvider(ArkColor.TextTertiary),
                                    textAlign = TextAlign.Center,
                                ),
                        )
                    }
                } else if (page != null) {
                    LazyColumn(modifier = GlanceModifier.fillMaxHeight()) {
                        items(page.calculations) { quick ->
                            Column {
                                QuickCalculationItem(
                                    quick = quick,
                                    context = context,
                                )
                                Spacer(
                                    modifier =
                                        GlanceModifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(Color.Gray.copy(alpha = 0.2f))
                                            .padding(vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
