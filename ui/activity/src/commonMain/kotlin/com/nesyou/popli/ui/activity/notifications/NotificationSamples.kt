package com.nesyou.popli.ui.activity.notifications

import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_arrow_up
import com.nesyou.popli.resources.ic_check
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_message_circle
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_star
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.notification_body_0
import com.nesyou.popli.resources.notification_body_1
import com.nesyou.popli.resources.notification_body_2
import com.nesyou.popli.resources.notification_body_3
import com.nesyou.popli.resources.notification_body_4
import com.nesyou.popli.resources.notification_body_5
import com.nesyou.popli.resources.notification_body_6
import com.nesyou.popli.resources.notification_body_7
import com.nesyou.popli.resources.notification_body_8
import com.nesyou.popli.resources.notification_title_0
import com.nesyou.popli.resources.notification_title_1
import com.nesyou.popli.resources.notification_title_2
import com.nesyou.popli.resources.notification_title_3
import com.nesyou.popli.resources.notification_title_4
import com.nesyou.popli.resources.notification_title_5
import com.nesyou.popli.resources.notification_title_6
import com.nesyou.popli.resources.notification_title_7
import com.nesyou.popli.resources.notification_title_8
import com.nesyou.popli.resources.notification_today
import com.nesyou.popli.resources.notification_week
import com.nesyou.popli.resources.notification_yesterday
import com.nesyou.popli.resources.time_12m
import com.nesyou.popli.resources.time_28m
import com.nesyou.popli.resources.time_2m
import com.nesyou.popli.resources.time_3d
import com.nesyou.popli.resources.time_4d
import com.nesyou.popli.resources.time_yesterday_1024
import com.nesyou.popli.resources.time_yesterday_1412
import com.nesyou.popli.resources.time_yesterday_1630

internal val sampleNotifications = listOf(
    NotificationItem(id = 0, title = Res.string.notification_title_0, body = Res.string.notification_body_0, time = Res.string.time_2m, group = Res.string.notification_today, category = NotificationCategory.Bids, icon = Res.drawable.ic_arrow_up, image = "https://images.stockx.com/images/Air-Jordan-4-Retro-White-Thunder-Product.jpg?w=300", avatar = false, unread = true, positive = false, urgent = false),
    NotificationItem(id = 1, title = Res.string.notification_title_1, body = Res.string.notification_body_1, time = Res.string.time_12m, group = Res.string.notification_today, category = NotificationCategory.Bids, icon = Res.drawable.ic_clock, image = "https://images.stockx.com/images/Nike-Dunk-Low-University-Blue-2021-Product.jpg?w=300", avatar = false, unread = true, positive = false, urgent = true),
    NotificationItem(id = 2, title = Res.string.notification_title_2, body = Res.string.notification_body_2, time = Res.string.time_28m, group = Res.string.notification_today, category = NotificationCategory.Messages, icon = Res.drawable.ic_message_circle, image = "https://i.pravatar.cc/180?img=12", avatar = true, unread = true, positive = false, urgent = false),
    NotificationItem(id = 3, title = Res.string.notification_title_3, body = Res.string.notification_body_3, time = Res.string.time_yesterday_1630, group = Res.string.notification_yesterday, category = NotificationCategory.Bids, icon = Res.drawable.ic_star, image = "https://images.stockx.com/images/adidas-Yeezy-Boost-350-V2-Cream-White-Product.jpg?w=300", avatar = false, unread = false, positive = true, urgent = false),
    NotificationItem(id = 4, title = Res.string.notification_title_4, body = Res.string.notification_body_4, time = Res.string.time_yesterday_1412, group = Res.string.notification_yesterday, category = NotificationCategory.System, icon = Res.drawable.ic_check, image = "https://images.stockx.com/images/Air-Jordan-1-Retro-High-OG-Chicago-Reimagined-Product.jpg?w=300", avatar = false, unread = false, positive = true, urgent = false),
    NotificationItem(id = 5, title = Res.string.notification_title_5, body = Res.string.notification_body_5, time = Res.string.time_yesterday_1024, group = Res.string.notification_yesterday, category = NotificationCategory.System, icon = Res.drawable.ic_package, image = null, avatar = false, unread = false, positive = false, urgent = false),
    NotificationItem(id = 6, title = Res.string.notification_title_6, body = Res.string.notification_body_6, time = Res.string.time_3d, group = Res.string.notification_week, category = NotificationCategory.Messages, icon = Res.drawable.ic_message_circle, image = "https://i.pravatar.cc/180?img=47", avatar = true, unread = false, positive = false, urgent = false),
    NotificationItem(id = 7, title = Res.string.notification_title_7, body = Res.string.notification_body_7, time = Res.string.time_4d, group = Res.string.notification_week, category = NotificationCategory.System, icon = Res.drawable.ic_tag, image = null, avatar = false, unread = false, positive = false, urgent = false),
    NotificationItem(id = 8, title = Res.string.notification_title_8, body = Res.string.notification_body_8, time = Res.string.time_4d, group = Res.string.notification_week, category = NotificationCategory.System, icon = Res.drawable.ic_heart, image = "https://images.stockx.com/images/Air-Jordan-3-Retro-White-Cement-Reimagined-Product.jpg?w=300", avatar = false, unread = false, positive = false, urgent = true),
)
