package com.example.posely.data

import androidx.annotation.DrawableRes
import com.example.posely.R

/** 姿势库分类。ALL 仅用于筛选，不作为姿势自身分类。 */
enum class PoseCategory(val label: String) {
    ALL("全部"),
    PORTRAIT("人像半身"),
    FULL_BODY("全身站姿"),
}

data class Pose(
    val id: String,
    val title: String,
    val hint: String,
    val category: PoseCategory,
    @param:DrawableRes val imageRes: Int,
)

/**
 * 内置姿势库。
 *
 * 新增姿势只需两件事：把图片放进 res/drawable-nodpi，在这里加一条记录。
 */
object PoseLibrary {

    val poses: List<Pose> = listOf(
        Pose(
            id = "portrait_wall",
            title = "倚墙插兜",
            hint = "重心压在后脚，肩膀放松下沉，别耸肩",
            category = PoseCategory.PORTRAIT,
            imageRes = R.drawable.pose_portrait_wall,
        ),
        Pose(
            id = "portrait_lookback",
            title = "回眸侧颜",
            hint = "下巴微收，肩线朝镜头转 45°，露出侧脸轮廓",
            category = PoseCategory.PORTRAIT,
            imageRes = R.drawable.pose_portrait_lookback,
        ),
        Pose(
            id = "portrait_seated",
            title = "坐姿托腮",
            hint = "手肘落在膝上，脊柱别塌，脖子保持延伸",
            category = PoseCategory.PORTRAIT,
            imageRes = R.drawable.pose_portrait_seated,
        ),
        Pose(
            id = "full_walk",
            title = "街头行走",
            hint = "前脚跟先着地，手臂自然摆动，视线看前方",
            category = PoseCategory.FULL_BODY,
            imageRes = R.drawable.pose_full_walk,
        ),
        Pose(
            id = "full_openarms",
            title = "张臂舒展",
            hint = "胸腔打开，手臂略高于肩，手掌放松别绷紧",
            category = PoseCategory.FULL_BODY,
            imageRes = R.drawable.pose_full_openarms,
        ),
        Pose(
            id = "full_crouch",
            title = "低蹲街拍",
            hint = "一膝抬高，手肘搭在膝上，形成稳定的三角构图",
            category = PoseCategory.FULL_BODY,
            imageRes = R.drawable.pose_full_crouch,
        ),
    )

    fun byId(id: String): Pose? = poses.firstOrNull { it.id == id }

    fun filtered(category: PoseCategory): List<Pose> =
        if (category == PoseCategory.ALL) poses else poses.filter { it.category == category }
}
