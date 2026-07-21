<template>
  <div class="health-container">
    <div class="page-header">
      <h2 class="page-title">健康管理</h2>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="health-tabs">
      <el-tab-pane label="健康打卡" name="checkin">
        <div class="checkin-content">
          <div class="checkin-grid">
            <div 
              class="checkin-card" 
              v-for="item in checkinItems" 
              :key="item.id"
              :class="{ checked: checkinData[item.id] }" 
              @click="toggleCheckin(item.id)"
            >
              <div class="checkin-icon" :style="{ backgroundColor: item.color + '20', color: item.color }">
                <el-icon><component :is="getIcon(item.icon)" /></el-icon>
              </div>
              <div class="checkin-info">
                <h3 class="checkin-title">{{ item.name }}</h3>
                <p class="checkin-desc">{{ checkinData[item.id] ? '已打卡' : '点击打卡' }}</p>
              </div>
              <div class="checkin-badge" v-if="checkinData[item.id]">
                <el-icon><Check /></el-icon>
              </div>
            </div>
          </div>
          
          <div class="checkin-actions">
            <el-date-picker
              v-model="selectedCheckinDate"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
              :disabled-date="(date) => date > new Date()"
              @change="handleCheckinDateChange"
              class="checkin-date-picker"
            />
            <el-button type="primary" @click="showAddItemDialog = true">
              <el-icon><Plus /></el-icon>
              添加打卡项目
            </el-button>
            <el-button @click="showManageItemsDialog = true">
              <el-icon><Edit /></el-icon>
              管理打卡项目
            </el-button>
          </div>

          <div class="checkin-stats">
            <div class="stat-item">
              <span class="stat-value">{{ checkedCount }}</span>
              <span class="stat-label">今日已打卡</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ streakDays }}</span>
              <span class="stat-label">连续打卡天数</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ weeklyAverage }}%</span>
              <span class="stat-label">本周打卡率</span>
            </div>
          </div>

          <div class="checkin-calendar">
            <div class="calendar-header">
              <el-button type="text" @click="prevCheckinMonth">
                <el-icon><ArrowLeft /></el-icon>
              </el-button>
              <span class="calendar-title">{{ checkinCurrentMonth }}</span>
              <el-button type="text" @click="nextCheckinMonth">
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
            <div class="calendar-grid-container">
              <div class="calendar-grid">
                <div class="calendar-weekday" v-for="day in weekdays" :key="day">{{ day }}</div>
                <div 
                  class="calendar-day" 
                  v-for="(day, index) in checkinCalendarDays" 
                  :key="index"
                  :class="{ 
                    empty: !day.date,
                    today: day.isToday,
                    checked: day.checkedCount > 0
                  }"
                  @click="showDayCheckin(day)"
                >
                  <span class="day-number" v-if="day.date">{{ day.date }}</span>
                  <div v-if="day.checkedCount > 0" class="day-indicators">
                    <div 
                      class="indicator-dot" 
                      v-for="(checkinItem, idx) in day.checkedItems" 
                      :key="idx"
                      :style="{ backgroundColor: checkinItem.color }"
                    ></div>
                  </div>
                </div>
              </div>
            </div>
            <div class="calendar-legend">
              <span class="legend-title">打卡图标说明：</span>
              <span class="legend-item" v-for="item in checkinItems" :key="item.id">
                <span class="legend-dot" :style="{ backgroundColor: item.color }"></span>{{ item.name }}
              </span>
            </div>
          </div>

          <div class="checkin-chart">
            <div class="chart-header">
              <span class="chart-title">{{ selectedDateStr || '今日' }}打卡详情</span>
              <el-date-picker 
                v-model="selectedDateStr" 
                type="date" 
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                @change="loadSelectedDayData"
              ></el-date-picker>
            </div>
            <div class="chart-bars">
              <div class="bar-item" v-for="item in checkinChartData" :key="item.key">
                <div class="bar-container">
                  <div 
                    class="bar-fill" 
                    :style="{ height: item.checked ? '100%' : '0%', backgroundColor: item.color }"
                  ></div>
                  <el-icon class="bar-icon" :class="{ checked: item.checked }"><component :is="item.icon" /></el-icon>
                </div>
                <span class="bar-label">{{ item.label }}</span>
              </div>
            </div>
          </div>

          <el-dialog title="当日打卡详情" v-model="showDayCheckinDialog" width="400px">
            <div v-if="selectedDayCheckin.length > 0">
              <div class="day-checkin-list">
                <div class="day-checkin-item" v-for="item in selectedDayCheckin" :key="item.id">
                  <el-icon><Check /></el-icon>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </div>
            <div v-else>
              <p class="text-center">当日暂无打卡记录</p>
            </div>
            <template #footer>
              <el-button @click="showDayCheckinDialog = false">关闭</el-button>
            </template>
          </el-dialog>

          <el-dialog title="添加打卡项目" v-model="showAddItemDialog" width="400px">
            <el-form :model="addItemForm" label-width="80px">
              <el-form-item label="项目名称" required>
                <el-input v-model="addItemForm.name" placeholder="请输入项目名称"></el-input>
              </el-form-item>
              <el-form-item label="图标">
                <el-select v-model="addItemForm.icon" placeholder="请选择图标">
                  <el-option label="水滴（喝水）" value="Pouring"></el-option>
                  <el-option label="热水" value="HotWater"></el-option>
                  <el-option label="月亮（睡眠）" value="Moon"></el-option>
                  <el-option label="房子" value="House"></el-option>
                  <el-option label="足球（运动）" value="Football"></el-option>
                  <el-option label="自行车" value="Bicycle"></el-option>
                  <el-option label="计步器" value="Odometer"></el-option>
                  <el-option label="太阳（早餐）" value="Sunny"></el-option>
                  <el-option label="苹果" value="Apple"></el-option>
                  <el-option label="餐具" value="ForkSpoon"></el-option>
                  <el-option label="奶茶" value="MilkTea"></el-option>
                  <el-option label="咖啡" value="Coffee"></el-option>
                  <el-option label="书本" value="Notebook"></el-option>
                  <el-option label="学校" value="School"></el-option>
                  <el-option label="急救箱（健康）" value="FirstAidKit"></el-option>
                  <el-option label="视频" value="VideoCamera"></el-option>
                  <el-option label="电脑" value="Monitor"></el-option>
                  <el-option label="耳机" value="Headset"></el-option>
                  <el-option label="闪电" value="Lightning"></el-option>
                  <el-option label="食物" value="Food"></el-option>
                  <el-option label="甜点" value="Dessert"></el-option>
                  <el-option label="冷饮" value="ColdDrink"></el-option>
                  <el-option label="冰饮" value="IceDrink"></el-option>
                  <el-option label="冰淇淋" value="IceCream"></el-option>
                  <el-option label="阴天" value="Cloudy"></el-option>
                  <el-option label="下雨" value="Drizzling"></el-option>
                  <el-option label="夜晚" value="MoonNight"></el-option>
                  <el-option label="位置" value="Location"></el-option>
                  <el-option label="用户" value="User"></el-option>
                  <el-option label="数据分析" value="DataAnalysis"></el-option>
                  <el-option label="趋势" value="TrendCharts"></el-option>
                  <el-option label="汉堡" value="Burger"></el-option>
                  <el-option label="碗" value="Bowl"></el-option>
                  <el-option label="樱桃" value="Cherry"></el-option>
                  <el-option label="鸡肉" value="Chicken"></el-option>
                  <el-option label="盘子" value="Dish"></el-option>
                  <el-option label="葡萄" value="Grape"></el-option>
                  <el-option label="棒棒糖" value="Lollipop"></el-option>
                  <el-option label="橙子" value="Orange"></el-option>
                  <el-option label="梨子" value="Pear"></el-option>
                  <el-option label="西瓜" value="Watermelon"></el-option>
                  <el-option label="奖杯" value="Trophy"></el-option>
                  <el-option label="奖牌" value="Medal"></el-option>
                  <el-option label="星星" value="Star"></el-option>
                  <el-option label="铃铛" value="Bell"></el-option>
                  <el-option label="消息" value="Message"></el-option>
                  <el-option label="电话" value="Phone"></el-option>
                  <el-option label="地图" value="MapLocation"></el-option>
                  <el-option label="指南针" value="Compass"></el-option>
                  <el-option label="公文包" value="Briefcase"></el-option>
                  <el-option label="钱包" value="Wallet"></el-option>
                  <el-option label="银行卡" value="CreditCard"></el-option>
                  <el-option label="金币" value="Coin"></el-option>
                  <el-option label="钱" value="Money"></el-option>
                  <el-option label="闹钟" value="AlarmClock"></el-option>
                  <el-option label="手表" value="Watch"></el-option>
                  <el-option label="秒表" value="Stopwatch"></el-option>
                  <el-option label="礼物" value="Present"></el-option>
                  <el-option label="分享" value="Share"></el-option>
                  <el-option label="设置" value="Setting"></el-option>
                  <el-option label="搜索" value="Search"></el-option>
                  <el-option label="购物车" value="ShoppingCart"></el-option>
                  <el-option label="购物袋" value="ShoppingBag"></el-option>
                  <el-option label="图片" value="Picture"></el-option>
                  <el-option label="上传" value="Upload"></el-option>
                  <el-option label="下载" value="Download"></el-option>
                  <el-option label="旗帜" value="Flag"></el-option>
                  <el-option label="船" value="Ship"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="颜色">
                <el-color-picker v-model="addItemForm.color" show-alpha></el-color-picker>
              </el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="showAddItemDialog = false">取消</el-button>
              <el-button type="primary" @click="saveCheckinItem">确定</el-button>
            </template>
          </el-dialog>

          <el-dialog title="管理打卡项目" v-model="showManageItemsDialog" width="600px">
            <div class="manage-items-list">
              <div class="manage-item" v-for="item in checkinItems" :key="item.id">
                <div class="manage-item-icon" :style="{ backgroundColor: item.color + '20', color: item.color }">
                  <el-icon><component :is="getIcon(item.icon)" /></el-icon>
                </div>
                <span class="manage-item-name">{{ item.name }}</span>
                <div class="manage-item-actions">
                  <el-button type="text" @click="editCheckinItem(item)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="text" @click="deleteCheckinItem(item.id)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
            <template #footer>
              <el-button @click="showManageItemsDialog = false">关闭</el-button>
            </template>
          </el-dialog>

          <el-dialog title="修改打卡项目" v-model="showEditItemDialog" width="400px">
            <el-form :model="editItemForm" label-width="80px">
              <el-form-item label="项目名称" required>
                <el-input v-model="editItemForm.name" placeholder="请输入项目名称"></el-input>
              </el-form-item>
              <el-form-item label="图标">
                <el-select v-model="editItemForm.icon" placeholder="请选择图标">
                  <el-option label="水滴（喝水）" value="Pouring"></el-option>
                  <el-option label="热水" value="HotWater"></el-option>
                  <el-option label="月亮（睡眠）" value="Moon"></el-option>
                  <el-option label="房子" value="House"></el-option>
                  <el-option label="足球（运动）" value="Football"></el-option>
                  <el-option label="自行车" value="Bicycle"></el-option>
                  <el-option label="计步器" value="Odometer"></el-option>
                  <el-option label="太阳（早餐）" value="Sunny"></el-option>
                  <el-option label="苹果" value="Apple"></el-option>
                  <el-option label="餐具" value="ForkSpoon"></el-option>
                  <el-option label="奶茶" value="MilkTea"></el-option>
                  <el-option label="咖啡" value="Coffee"></el-option>
                  <el-option label="书本" value="Notebook"></el-option>
                  <el-option label="学校" value="School"></el-option>
                  <el-option label="急救箱（健康）" value="FirstAidKit"></el-option>
                  <el-option label="视频" value="VideoCamera"></el-option>
                  <el-option label="电脑" value="Monitor"></el-option>
                  <el-option label="耳机" value="Headset"></el-option>
                  <el-option label="闪电" value="Lightning"></el-option>
                  <el-option label="食物" value="Food"></el-option>
                  <el-option label="甜点" value="Dessert"></el-option>
                  <el-option label="冷饮" value="ColdDrink"></el-option>
                  <el-option label="冰饮" value="IceDrink"></el-option>
                  <el-option label="冰淇淋" value="IceCream"></el-option>
                  <el-option label="阴天" value="Cloudy"></el-option>
                  <el-option label="下雨" value="Drizzling"></el-option>
                  <el-option label="夜晚" value="MoonNight"></el-option>
                  <el-option label="位置" value="Location"></el-option>
                  <el-option label="用户" value="User"></el-option>
                  <el-option label="数据分析" value="DataAnalysis"></el-option>
                  <el-option label="趋势" value="TrendCharts"></el-option>
                  <el-option label="汉堡" value="Burger"></el-option>
                  <el-option label="碗" value="Bowl"></el-option>
                  <el-option label="樱桃" value="Cherry"></el-option>
                  <el-option label="鸡肉" value="Chicken"></el-option>
                  <el-option label="盘子" value="Dish"></el-option>
                  <el-option label="葡萄" value="Grape"></el-option>
                  <el-option label="棒棒糖" value="Lollipop"></el-option>
                  <el-option label="橙子" value="Orange"></el-option>
                  <el-option label="梨子" value="Pear"></el-option>
                  <el-option label="西瓜" value="Watermelon"></el-option>
                  <el-option label="奖杯" value="Trophy"></el-option>
                  <el-option label="奖牌" value="Medal"></el-option>
                  <el-option label="星星" value="Star"></el-option>
                  <el-option label="铃铛" value="Bell"></el-option>
                  <el-option label="消息" value="Message"></el-option>
                  <el-option label="电话" value="Phone"></el-option>
                  <el-option label="地图" value="MapLocation"></el-option>
                  <el-option label="指南针" value="Compass"></el-option>
                  <el-option label="公文包" value="Briefcase"></el-option>
                  <el-option label="钱包" value="Wallet"></el-option>
                  <el-option label="银行卡" value="CreditCard"></el-option>
                  <el-option label="金币" value="Coin"></el-option>
                  <el-option label="钱" value="Money"></el-option>
                  <el-option label="闹钟" value="AlarmClock"></el-option>
                  <el-option label="手表" value="Watch"></el-option>
                  <el-option label="秒表" value="Stopwatch"></el-option>
                  <el-option label="礼物" value="Present"></el-option>
                  <el-option label="分享" value="Share"></el-option>
                  <el-option label="设置" value="Setting"></el-option>
                  <el-option label="搜索" value="Search"></el-option>
                  <el-option label="购物车" value="ShoppingCart"></el-option>
                  <el-option label="购物袋" value="ShoppingBag"></el-option>
                  <el-option label="图片" value="Picture"></el-option>
                  <el-option label="上传" value="Upload"></el-option>
                  <el-option label="下载" value="Download"></el-option>
                  <el-option label="旗帜" value="Flag"></el-option>
                  <el-option label="船" value="Ship"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="颜色">
                <el-color-picker v-model="editItemForm.color" show-alpha></el-color-picker>
              </el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="showEditItemDialog = false">取消</el-button>
              <el-button type="primary" @click="updateCheckinItem">确定</el-button>
            </template>
          </el-dialog>
        </div>
      </el-tab-pane>

      <el-tab-pane label="生理期记录" name="period">
        <div class="period-content">
          <div class="period-top">
            <div class="period-calendar">
              <div class="calendar-header">
                <el-button type="text" @click="prevMonth">
                  <el-icon><ArrowLeft /></el-icon>
                </el-button>
                <span class="calendar-title">{{ currentMonth }}</span>
                <el-button type="text" @click="nextMonth">
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
              <div class="calendar-grid">
                <div class="calendar-weekday" v-for="day in weekdays" :key="day">{{ day }}</div>
                <div 
                  class="calendar-day" 
                  v-for="(day, index) in calendarDays" 
                  :key="index"
                  :class="{ 
                    empty: !day.date,
                    period: day.isPeriod,
                    predicted: day.isPredicted,
                    today: day.isToday
                  }"
                >
                  <span v-if="day.date">{{ day.date }}</span>
                </div>
              </div>
            </div>

            <div class="period-info">
              <div class="info-card">
                <div class="info-icon">
                  <el-icon><Calendar /></el-icon>
                </div>
                <div class="info-content">
                  <p class="info-title">上次经期</p>
                  <p class="info-value">{{ periodData.lastDate || '未记录' }}</p>
                </div>
              </div>
              <div class="info-card">
                <div class="info-icon">
                  <el-icon><Clock /></el-icon>
                </div>
                <div class="info-content">
                  <p class="info-title">预计下次</p>
                  <p class="info-value">{{ periodData.nextDate || '计算中...' }}</p>
                </div>
              </div>
              <div class="info-card">
                <div class="info-icon">
                  <el-icon><Timer /></el-icon>
                </div>
                <div class="info-content">
                  <p class="info-title">距离下次</p>
                  <p class="info-value">{{ periodData.daysLeft }}天</p>
                </div>
              </div>

              <el-button type="primary" class="record-btn" @click="showPeriodDialog = true">
                <el-icon><Plus /></el-icon>
                记录经期
              </el-button>
            </div>
          </div>

          <div class="period-history">
            <div class="history-header">
              <h3 class="history-title">历史记录</h3>
            </div>
            <div class="history-list" v-if="periodHistory.length > 0">
              <div class="history-item" v-for="item in periodHistory" :key="item.id">
                <div class="history-date">
                  <span>{{ formatDate(item.startDate) }}</span>
                  <span class="arrow">→</span>
                  <span>{{ formatDate(item.endDate) }}</span>
                </div>
                <div class="history-info">
                  <span class="pain-tag" :class="item.painLevel">{{ getPainText(item.painLevel) }}</span>
                  <span v-if="item.remark" class="history-remark">{{ item.remark }}</span>
                </div>
                <div class="history-actions">
                  <el-button type="text" @click="editPeriod(item)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="text" @click="deletePeriod(item.id)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
            <div class="empty-state" v-else>
              <p>暂无历史记录</p>
            </div>
          </div>
        </div>

        <el-dialog :title="periodForm.id ? '修改经期记录' : '记录经期'" v-model="showPeriodDialog" width="400px">
          <el-form :model="periodForm" label-width="80px">
            <el-form-item label="开始日期">
              <el-date-picker v-model="periodForm.startDate" type="date" placeholder="选择日期" style="width: 100%"></el-date-picker>
            </el-form-item>
            <el-form-item label="结束日期">
              <el-date-picker v-model="periodForm.endDate" type="date" placeholder="选择日期" style="width: 100%"></el-date-picker>
            </el-form-item>
            <el-form-item label="痛经程度">
              <el-select v-model="periodForm.painLevel" placeholder="请选择">
                <el-option label="无" value="none"></el-option>
                <el-option label="轻微" value="light"></el-option>
                <el-option label="中度" value="medium"></el-option>
                <el-option label="严重" value="severe"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="periodForm.remark" type="textarea" placeholder="备注信息"></el-input>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showPeriodDialog = false">取消</el-button>
            <el-button type="primary" @click="savePeriod">确定</el-button>
          </template>
        </el-dialog>

      </el-tab-pane>

      <el-tab-pane label="药品管理" name="medicine">
        <div class="medicine-content">
          <div class="content-header">
            <span class="content-title">我的药品</span>
            <el-button type="primary" @click="openAddMedicineDialog">
              <el-icon><Plus /></el-icon>
              添加药品
            </el-button>
          </div>

          <div class="medicine-list" v-if="medicineList.length > 0">
            <div class="medicine-card" v-for="item in medicineList" :key="item.id">
              <div class="medicine-icon">
                <el-icon><FirstAidKit /></el-icon>
              </div>
              <div class="medicine-info">
                <h3 class="medicine-name">{{ item.name }}</h3>
                <p class="medicine-spec">{{ item.spec }}</p>
                <div class="medicine-meta">
                  <span class="meta-item">有效期至：{{ formatDate(item.expiryDate) }}</span>
                  <span class="meta-item">每日{{ item.dosage }}</span>
                </div>
              </div>
              <div class="medicine-status" :class="getExpiryClass(item.expiryDate)">
                {{ getExpiryText(item.expiryDate) }}
              </div>
              <div class="medicine-actions">
                <el-button type="text" @click="editMedicine(item)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="text" @click="deleteMedicine(item.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
          <div class="empty-state" v-else>
            <el-icon class="empty-icon"><FirstAidKit /></el-icon>
            <p>暂无药品记录</p>
            <el-button type="primary" @click="openAddMedicineDialog">添加药品</el-button>
          </div>
        </div>

        <el-dialog :title="medicineForm.id ? '修改药品' : '添加药品'" v-model="showMedicineDialog" width="450px">
          <el-form :model="medicineForm" label-width="80px">
            <el-form-item label="药品名称" required>
              <el-input v-model="medicineForm.name" placeholder="请输入药品名称"></el-input>
            </el-form-item>
            <el-form-item label="规格">
              <el-input v-model="medicineForm.spec" placeholder="如：10mg*30片"></el-input>
            </el-form-item>
            <el-form-item label="有效期至">
              <el-date-picker v-model="medicineForm.expiryDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%"></el-date-picker>
            </el-form-item>
            <el-form-item label="服用剂量">
              <el-input v-model="medicineForm.dosage" placeholder="如：每日3次，每次1片"></el-input>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="medicineForm.remark" type="textarea" placeholder="备注信息"></el-input>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showMedicineDialog = false">取消</el-button>
            <el-button type="primary" @click="saveMedicine">确定</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>

      <el-tab-pane label="医疗档案" name="medical">
        <div class="medical-content">
          <div class="content-header">
            <span class="content-title">{{ medicalActiveTab === 'exam' ? '体检报告' : '就医记录' }}</span>
            <el-button type="primary" @click="medicalActiveTab === 'exam' ? showMedicalDialog = true : showMedicalRecordDialog = true">
              <el-icon><Plus /></el-icon>
              {{ medicalActiveTab === 'exam' ? '添加报告' : '添加记录' }}
            </el-button>
          </div>

          <div class="medical-tabs">
            <el-button 
              :class="{ active: medicalActiveTab === 'exam' }" 
              @click="medicalActiveTab = 'exam'"
            >体检报告</el-button>
            <el-button 
              :class="{ active: medicalActiveTab === 'record' }" 
              @click="medicalActiveTab = 'record'"
            >就医记录</el-button>
          </div>

          <div class="medical-list" v-if="medicalActiveTab === 'exam' && medicalList.length > 0">
            <div class="medical-card" v-for="item in medicalList" :key="item.id">
              <div class="medical-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="medical-info">
                <h3 class="medical-title">{{ item.title }}</h3>
                <p class="medical-date">{{ formatDate(item.examDate) }} | {{ item.hospital }}</p>
                <p class="medical-summary">{{ item.summary }}</p>
                <div v-if="item.followUpDate" class="follow-up">
                  <el-icon><Clock /></el-icon>
                  <span>复查提醒：{{ formatDate(item.followUpDate) }}</span>
                </div>
                <div v-if="item.filePath" class="file-preview">
                  <el-button type="primary" size="small" @click="previewFile(item)">
                    <el-icon><View /></el-icon>
                    查看附件
                  </el-button>
                  <span class="file-name">{{ item.fileName }}</span>
                </div>
              </div>
              <div class="medical-actions">
                <el-button type="text" @click="previewFile(item)" :disabled="!item.filePath" :title="item.filePath ? '查看报告' : '暂无附件'">
                  <el-icon><View /></el-icon>
                </el-button>
                <el-button type="text" @click="editMedical(item)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="text" @click="deleteMedical(item.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>

          <div class="medical-list" v-else-if="medicalActiveTab === 'record' && medicalRecords.length > 0">
            <div class="medical-card" v-for="item in medicalRecords" :key="item.id">
              <div class="medical-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="medical-info">
                <h3 class="medical-title">{{ item.diagnosis }}</h3>
                <p class="medical-date">{{ formatDate(item.visitDate) }} | {{ item.hospital }} | {{ item.doctor }}</p>
                <p class="medical-summary">{{ item.treatment }}</p>
                <div v-if="item.followUpDate" class="follow-up">
                  <el-icon><Clock /></el-icon>
                  <span>复诊提醒：{{ formatDate(item.followUpDate) }}</span>
                </div>
              </div>
              <div class="medical-actions">
                <el-button type="text" @click="editMedicalRecord(item)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="text" @click="deleteMedicalRecord(item.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>

          <div class="empty-state" v-else>
            <el-icon class="empty-icon"><Document /></el-icon>
            <p>{{ medicalActiveTab === 'exam' ? '暂无体检记录' : '暂无就医记录' }}</p>
            <el-button type="primary" @click="medicalActiveTab === 'exam' ? showMedicalDialog = true : showMedicalRecordDialog = true">
              {{ medicalActiveTab === 'exam' ? '添加报告' : '添加记录' }}
            </el-button>
          </div>
        </div>

        <el-dialog :title="medicalForm.id ? '修改体检报告' : '添加体检报告'" v-model="showMedicalDialog" width="500px">
          <el-form :model="medicalForm" label-width="80px">
            <el-form-item label="报告标题" required>
              <el-input v-model="medicalForm.title" placeholder="如：2024年度体检报告"></el-input>
            </el-form-item>
            <el-form-item label="体检日期">
              <el-date-picker v-model="medicalForm.examDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
            </el-form-item>
            <el-form-item label="体检医院">
              <el-input v-model="medicalForm.hospital" placeholder="请输入医院名称"></el-input>
            </el-form-item>
            <el-form-item label="报告摘要">
              <el-input v-model="medicalForm.summary" type="textarea" placeholder="简要描述体检结果"></el-input>
            </el-form-item>
            <el-form-item label="复查时间">
              <el-date-picker v-model="medicalForm.followUpDate" type="date" placeholder="选择复查日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
            </el-form-item>
            <el-form-item label="上传附件">
              <el-upload
                ref="uploadRef"
                :auto-upload="false"
                :limit="1"
                :on-change="handleFileChange"
                :on-exceed="handleExceed"
                accept=".jpg,.jpeg,.png,.gif,.bmp,.webp,.pdf,.doc,.docx"
              >
                <el-button type="primary">选择文件</el-button>
                <template #tip>
                  <div class="el-upload__tip">支持图片、PDF、Word文档</div>
                </template>
              </el-upload>
              <div v-if="medicalForm.fileName" class="current-file">
                当前文件：{{ medicalForm.fileName }}
              </div>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showMedicalDialog = false">取消</el-button>
            <el-button type="primary" @click="saveMedical">确定</el-button>
          </template>
        </el-dialog>

        <el-dialog :title="medicalRecordForm.id ? '修改就医记录' : '添加就医记录'" v-model="showMedicalRecordDialog" width="450px">
          <el-form :model="medicalRecordForm" label-width="80px">
            <el-form-item label="诊断结果" required>
              <el-input v-model="medicalRecordForm.diagnosis" placeholder="如：感冒"></el-input>
            </el-form-item>
            <el-form-item label="就诊日期">
              <el-date-picker v-model="medicalRecordForm.visitDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
            </el-form-item>
            <el-form-item label="就诊医院">
              <el-input v-model="medicalRecordForm.hospital" placeholder="请输入医院名称"></el-input>
            </el-form-item>
            <el-form-item label="主治医生">
              <el-input v-model="medicalRecordForm.doctor" placeholder="请输入医生姓名"></el-input>
            </el-form-item>
            <el-form-item label="治疗方案">
              <el-input v-model="medicalRecordForm.treatment" type="textarea" placeholder="描述治疗方案"></el-input>
            </el-form-item>
            <el-form-item label="复诊时间">
              <el-date-picker v-model="medicalRecordForm.followUpDate" type="date" placeholder="选择复诊日期（可选）" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showMedicalRecordDialog = false">取消</el-button>
            <el-button type="primary" @click="saveMedicalRecord">确定</el-button>
          </template>
        </el-dialog>

        <el-dialog title="附件预览" v-model="showPreviewDialog" width="800px">
          <div class="preview-container">
            <img v-if="previewItem && previewItem.fileType === 'image'" :src="getFileUrl(previewItem.filePath)" class="preview-image" />
            <div v-else-if="previewItem && previewItem.fileType === 'pdf'" class="preview-pdf">
              <iframe :src="getFileUrl(previewItem.filePath)" width="100%" height="500px"></iframe>
            </div>
            <div v-else class="preview-other">
              <p>该文件类型暂不支持在线预览</p>
              <el-button type="primary" @click="downloadFile(previewItem)">下载文件</el-button>
            </div>
          </div>
        </el-dialog>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { Moon, Sunny, Check, ArrowLeft, ArrowRight, Calendar, Clock, Timer, Plus, Edit, Delete, Document, View, Pouring, Football, FirstAidKit, Odometer, Coffee, Notebook, Ship, Apple, IceCream, MilkTea, Monitor, VideoCamera, Headset, Bicycle, Lightning, WindPower, HotWater, Food, Dessert, ColdDrink, IceDrink, ForkSpoon, School, User, DataAnalysis, TrendCharts, Cloudy, Drizzling, MoonNight, Location, Burger, Bowl, Cherry, Chicken, Dish, Grape, Lollipop, Orange, Pear, Watermelon, Trophy, Medal, Star, StarFilled, Bell, BellFilled, Message, ChatDotRound, Phone, PhoneFilled, MapLocation, Compass, Briefcase, Wallet, WalletFilled, CreditCard, Coin, Money, House, HomeFilled, AlarmClock, Watch, Stopwatch, Refresh, Share, Setting, Search, ShoppingCart, ShoppingBag, Present, Paperclip, Picture, Download, Upload, Flag, CircleCheck, CircleCheckFilled, CircleClose, CircleCloseFilled, CirclePlus, CirclePlusFilled, Minus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { healthCheckinApi, healthCheckinItemApi, medicalExamApi, medicalRecordApi, periodApi } from '../api/api'
import { getCurrentUserId } from '../utils/auth'

const iconMap = {
  Coffee, Notebook, Pouring, Moon, Football, Odometer, Sunny, FirstAidKit, Ship,
  Apple, IceCream, MilkTea, 
  ForkSpoon, Monitor, VideoCamera, Headset, Bicycle, 
  Lightning, WindPower,
  HotWater, Food, Dessert, ColdDrink, IceDrink, 
  Cloudy, Drizzling, MoonNight, Location, User,
  DataAnalysis, TrendCharts,
  Burger, Bowl, Cherry, Chicken, Dish, Grape, 
  Lollipop, Orange, Pear, Watermelon, Trophy, Medal, 
  Star, StarFilled, Bell, BellFilled, Message, ChatDotRound, 
  Phone, PhoneFilled, MapLocation, Compass, 
  Briefcase, Wallet, WalletFilled, CreditCard, Coin, Money,
  House, HomeFilled, AlarmClock, Watch, Stopwatch, Refresh, 
  Share, Setting, Search, ShoppingCart, ShoppingBag, Present, 
  Paperclip, Picture, Download, Upload, Flag, 
  CircleCheck, CircleCheckFilled, CircleClose, CircleCloseFilled, 
  CirclePlus, CirclePlusFilled, Minus
}

const formatDate = (dateVal) => {
  if (!dateVal) return ''
  if (dateVal instanceof Date) {
    const year = dateVal.getFullYear()
    const month = String(dateVal.getMonth() + 1).padStart(2, '0')
    const day = String(dateVal.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
  if (typeof dateVal === 'string' && dateVal.includes('T')) {
    const date = new Date(dateVal)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
  return dateVal
}

const activeTab = ref(localStorage.getItem('healthActiveTab') || 'checkin')

const checkinItems = ref([])
const checkinData = ref({})

const checkedCount = computed(() => {
  return Object.values(checkinData.value).filter(Boolean).length
})

const streakDays = ref(7)
const weeklyAverage = ref(85)

const checkinHistory = ref({})
const today = new Date()
const todayStr = today.toISOString().split('T')[0]

const getIcon = (iconName) => {
  return iconMap[iconName] || Pouring
}

const showAddItemDialog = ref(false)
const showManageItemsDialog = ref(false)
const showEditItemDialog = ref(false)

const addItemForm = ref({
  name: '',
  icon: 'Pouring',
  color: '#6B5A7C'
})

const editItemForm = ref({
  id: null,
  name: '',
  icon: 'Pouring',
  color: '#6B5A7C'
})

const saveCheckinItem = async () => {
  if (!addItemForm.value.name) {
    ElMessage.warning('请输入项目名称')
    return
  }
  try {
    await healthCheckinItemApi.save(addItemForm.value)
    ElMessage.success('添加成功')
    showAddItemDialog.value = false
    addItemForm.value = { name: '', icon: 'Pouring', color: '#6B5A7C' }
    await loadCheckinItems()
    await loadTodayCheckin()
  } catch (error) {
    console.error('保存打卡项目失败:', error)
    ElMessage.error('保存失败')
  }
}

const editCheckinItem = (item) => {
  editItemForm.value = { ...item }
  showManageItemsDialog.value = false
  showEditItemDialog.value = true
}

const updateCheckinItem = async () => {
  if (!editItemForm.value.name) {
    ElMessage.warning('请输入项目名称')
    return
  }
  try {
    await healthCheckinItemApi.update(editItemForm.value)
    ElMessage.success('修改成功')
    showEditItemDialog.value = false
    await loadCheckinItems()
    await loadTodayCheckin()
  } catch (error) {
    console.error('修改打卡项目失败:', error)
    ElMessage.error('修改失败')
  }
}

const deleteCheckinItem = async (id) => {
  if (!confirm('确定要删除这个打卡项目吗？')) return
  try {
    await healthCheckinItemApi.delete(id)
    ElMessage.success('删除成功')
    await loadCheckinItems()
    await loadCheckinByDate(selectedCheckinDate.value || todayStr)
  } catch (error) {
    console.error('删除打卡项目失败:', error)
    ElMessage.error('删除失败')
  }
}

const loadCheckinItems = async () => {
  try {
    const items = await healthCheckinItemApi.list()
    checkinItems.value = items
    checkinItems.value.forEach(item => {
      if (checkinData.value[item.id] === undefined) {
        checkinData.value[item.id] = false
      }
    })
  } catch (error) {
    console.error('加载打卡项目失败:', error)
  }
}

const selectedCheckinDate = ref(todayStr)

const loadCheckinByDate = async (date) => {
  try {
    const data = await healthCheckinApi.getByDate(date)
    if (data && data.records) {
      checkinData.value = {}
      data.records.forEach(record => {
        checkinData.value[record.itemId] = record.checked === 1
      })
    } else {
      checkinData.value = {}
    }
  } catch (error) {
    console.error('加载打卡数据失败:', error)
  }
}

const loadTodayCheckin = async () => {
  selectedCheckinDate.value = todayStr
  await loadCheckinByDate(todayStr)
}

const loadSelectedDayData = async () => {
  if (selectedDateStr.value) {
    selectedCheckinDate.value = selectedDateStr.value
    await loadCheckinByDate(selectedDateStr.value)
  } else {
    selectedCheckinDate.value = todayStr
    await loadCheckinByDate(todayStr)
  }
}

const handleCheckinDateChange = async (date) => {
  if (date) {
    await loadCheckinByDate(date)
    selectedDateStr.value = date
  } else {
    await loadCheckinByDate(todayStr)
    selectedDateStr.value = ''
  }
}

const loadCheckinHistory = async () => {
  try {
    const result = await healthCheckinApi.getRecentDays(30)
    if (result && result.length > 0) {
      const history = {}
      result.forEach(dayData => {
        const dayDataMap = {}
        if (dayData.records) {
          dayData.records.forEach(record => {
            dayDataMap[record.itemId] = record.checked === 1
          })
        }
        history[dayData.checkinDate] = dayDataMap
      })
      checkinHistory.value = history
    }
  } catch (error) {
    console.error('加载打卡历史失败:', error)
  }
}

const loadCheckinStats = async () => {
  try {
    const data = await healthCheckinApi.getStats()
    if (data) {
      streakDays.value = data.streakDays || 0
      weeklyAverage.value = data.weeklyAverage || 0
    }
  } catch (error) {
    console.error('加载打卡统计失败:', error)
  }
}

const toggleCheckin = async (itemId) => {
  const previousValue = checkinData.value[itemId]
  checkinData.value[itemId] = !checkinData.value[itemId]
  try {
    const records = checkinItems.value.map(item => ({
      itemId: item.id,
      checked: checkinData.value[item.id] ? 1 : 0
    }))
    const targetDate = selectedCheckinDate.value || todayStr
    await healthCheckinApi.save(targetDate, records)
    await loadCheckinByDate(targetDate)
    await loadCheckinHistory()
    await loadCheckinStats()
    ElMessage.success(checkinData.value[itemId] ? '打卡成功' : '已取消')
  } catch (error) {
    console.error('保存打卡失败:', error)
    ElMessage.error('保存失败')
    checkinData.value[itemId] = previousValue
  }
}

const checkinCurrentDate = ref(new Date())
const checkinCurrentMonth = computed(() => {
  const year = checkinCurrentDate.value.getFullYear()
  const month = checkinCurrentDate.value.getMonth() + 1
  return `${year}年${month}月`
})

const checkinCalendarDays = computed(() => {
  const year = checkinCurrentDate.value.getFullYear()
  const month = checkinCurrentDate.value.getMonth()
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const days = []
  
  const startDay = firstDay.getDay()
  for (let i = 0; i < startDay; i++) {
    days.push({ date: null })
  }
  
  const monthDays = []
  for (let i = 1; i <= lastDay.getDate(); i++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(i).padStart(2, '0')}`
    
    let history = {}
    if (dateStr === todayStr) {
      for (const item of checkinItems.value) {
        history[item.id] = checkinData.value[item.id] || false
      }
    } else {
      history = checkinHistory.value[dateStr] || {}
    }
    
    const checkedItemIds = Object.keys(history).filter(k => history[k])
    const checkedItemsList = checkinItems.value.filter(item => checkedItemIds.includes(String(item.id)))
    
    monthDays.push({
      date: i,
      dateStr: dateStr,
      isToday: dateStr === todayStr,
      checkedItems: checkedItemsList,
      checkedCount: checkedItemsList.length
    })
  }
  
  return [...days, ...monthDays]
})

const prevCheckinMonth = () => {
  checkinCurrentDate.value = new Date(checkinCurrentDate.value.getFullYear(), checkinCurrentDate.value.getMonth() - 1, 1)
}

const nextCheckinMonth = () => {
  checkinCurrentDate.value = new Date(checkinCurrentDate.value.getFullYear(), checkinCurrentDate.value.getMonth() + 1, 1)
}

const showDayCheckinDialog = ref(false)
const selectedDayCheckin = ref([])

const showDayCheckin = async (day) => {
  if (!day.dateStr) return
  selectedCheckinDate.value = day.dateStr
  selectedDateStr.value = day.dateStr
  await loadCheckinByDate(day.dateStr)
}

const getCheckinText = (key) => {
  const texts = { water: '饮水', sleep: '睡眠', exercise: '运动', weight: '体重', breakfast: '早餐', lunch: '午餐', dinner: '晚餐' }
  return texts[key] || key
}

const selectedDateStr = ref('')

const checkinChartData = computed(() => {
  return checkinItems.value.map(item => ({
    key: item.id,
    label: item.name,
    icon: getIcon(item.icon),
    checked: checkinData.value[item.id] || false,
    color: item.color
  }))
})

const periodCurrentDate = ref(new Date())

const currentMonth = computed(() => {
  const year = periodCurrentDate.value.getFullYear()
  const month = periodCurrentDate.value.getMonth() + 1
  return `${year}年${month}月`
})

const weekdays = ['日', '一', '二', '三', '四', '五', '六']

const calendarDays = computed(() => {
  const year = periodCurrentDate.value.getFullYear()
  const month = periodCurrentDate.value.getMonth()
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)
  const startWeekday = firstDay.getDay()
  const daysInMonth = lastDay.getDate()
  
  const today = new Date()
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
  
  const days = []
  
  for (let i = 0; i < startWeekday; i++) {
    days.push({ date: null, isPeriod: false, isPredicted: false, isToday: false })
  }
  
  for (let i = 1; i <= daysInMonth; i++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(i).padStart(2, '0')}`
    const isPeriod = isDateInPeriod(dateStr)
    const isPredicted = isDatePredicted(dateStr)
    const isToday = dateStr === todayStr
    
    days.push({
      date: i,
      dateStr: dateStr,
      isPeriod: isPeriod,
      isPredicted: isPredicted,
      isToday: isToday
    })
  }
  
  const totalCells = Math.ceil(days.length / 7) * 7
  while (days.length < totalCells) {
    days.push({ date: null, isPeriod: false, isPredicted: false, isToday: false })
  }
  
  return days
})

const isDateInPeriod = (dateStr) => {
  return periodHistory.value.some(item => {
    return dateStr >= item.startDate && dateStr <= item.endDate
  })
}

const isDatePredicted = (dateStr) => {
  if (periodHistory.value.length === 0) return false
  
  const sortedHistory = [...periodHistory.value].sort((a, b) => 
    new Date(b.startDate) - new Date(a.startDate)
  )
  
  const lastPeriod = sortedHistory[0]
  if (!lastPeriod) return false
  
  let avgCycle = 28
  if (sortedHistory.length >= 2) {
    const cycles = []
    for (let i = 0; i < sortedHistory.length - 1; i++) {
      const diff = Math.abs(
        new Date(sortedHistory[i].startDate) - new Date(sortedHistory[i + 1].startDate)
      )
      cycles.push(Math.round(diff / (1000 * 60 * 60 * 24)))
    }
    avgCycle = Math.round(cycles.reduce((a, b) => a + b, 0) / cycles.length)
  }
  
  const lastStart = new Date(lastPeriod.startDate)
  const nextStart = new Date(lastStart)
  nextStart.setDate(nextStart.getDate() + avgCycle)
  
  const nextEnd = new Date(nextStart)
  nextEnd.setDate(nextEnd.getDate() + 5)
  
  const date = new Date(dateStr)
  return date >= nextStart && date <= nextEnd
}

const prevMonth = () => {
  const newDate = new Date(periodCurrentDate.value)
  newDate.setMonth(newDate.getMonth() - 1)
  periodCurrentDate.value = newDate
}

const nextMonth = () => {
  const newDate = new Date(periodCurrentDate.value)
  newDate.setMonth(newDate.getMonth() + 1)
  periodCurrentDate.value = newDate
}

const periodData = computed(() => {
  if (periodHistory.value.length === 0) {
    return { lastDate: '未记录', nextDate: '计算中...', daysLeft: '--' }
  }
  
  const sortedHistory = [...periodHistory.value].sort((a, b) => 
    new Date(b.startDate) - new Date(a.startDate)
  )
  
  const lastPeriod = sortedHistory[0]
  
  let lastStartDateStr = lastPeriod.startDate
  if (lastStartDateStr && lastStartDateStr.includes('T')) {
    lastStartDateStr = lastStartDateStr.split('T')[0]
  }
  const lastStartDate = new Date(lastStartDateStr)
  const lastDate = `${lastStartDate.getFullYear()}-${String(lastStartDate.getMonth() + 1).padStart(2, '0')}-${String(lastStartDate.getDate()).padStart(2, '0')}`
  
  let avgCycle = 28
  if (sortedHistory.length >= 2) {
    const cycles = []
    for (let i = 0; i < sortedHistory.length - 1; i++) {
      let date1 = sortedHistory[i].startDate
      let date2 = sortedHistory[i + 1].startDate
      
      if (date1 instanceof Date) {
        date1 = date1.toISOString().split('T')[0]
      } else if (typeof date1 === 'string' && date1.includes('T')) {
        date1 = date1.split('T')[0]
      }
      if (date2 instanceof Date) {
        date2 = date2.toISOString().split('T')[0]
      } else if (typeof date2 === 'string' && date2.includes('T')) {
        date2 = date2.split('T')[0]
      }
      const diff = Math.abs(new Date(date1) - new Date(date2))
      cycles.push(Math.round(diff / (1000 * 60 * 60 * 24)))
    }
    avgCycle = Math.round(cycles.reduce((a, b) => a + b, 0) / cycles.length)
  }
  
  avgCycle = Math.max(25, Math.min(avgCycle, 40))
  
  const nextStart = new Date(lastStartDate)
  nextStart.setDate(nextStart.getDate() + avgCycle)
  
  const nextDate = `${nextStart.getFullYear()}-${String(nextStart.getMonth() + 1).padStart(2, '0')}-${String(nextStart.getDate()).padStart(2, '0')}`
  
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  let daysLeft = Math.ceil((nextStart - today) / (1000 * 60 * 60 * 24))
  if (daysLeft < 0) {
    const overdueDays = Math.abs(daysLeft)
    const cyclesOverdue = Math.floor(overdueDays / avgCycle)
    nextStart.setDate(nextStart.getDate() + (cyclesOverdue + 1) * avgCycle)
    daysLeft = Math.ceil((nextStart - today) / (1000 * 60 * 60 * 24))
  }
  
  return {
    lastDate: lastDate,
    nextDate: nextDate,
    daysLeft: daysLeft > 0 ? daysLeft : 0
  }
})

const showPeriodDialog = ref(false)
const periodForm = ref({
  id: null,
  startDate: '',
  endDate: '',
  painLevel: '',
  remark: ''
})

const periodHistory = ref([])

const fetchPeriodHistory = async () => {
  try {
    periodHistory.value = await periodApi.list()
  } catch (error) {
    console.error('获取生理期记录失败:', error)
    ElMessage.error('生理期记录加载失败')
  }
}

const getPainText = (level) => {
  const texts = { none: '无痛', light: '轻微', medium: '中度', severe: '严重' }
  return texts[level] || level
}

const savePeriod = async () => {
  if (!periodForm.value.startDate) {
    ElMessage.warning('请选择开始日期')
    return
  }
  if (!periodForm.value.endDate) {
    ElMessage.warning('请选择结束日期')
    return
  }
  
  const formatDateStr = (date) => {
    if (date instanceof Date) {
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    }
    return date
  }
  
  const startDate = formatDateStr(periodForm.value.startDate)
  const endDate = formatDateStr(periodForm.value.endDate)
  
  if (startDate > endDate) {
    ElMessage.warning('开始日期不能晚于结束日期')
    return
  }
  
  try {
    const data = {
      startDate,
      endDate,
      painLevel: periodForm.value.painLevel,
      remark: periodForm.value.remark
    }
    
    if (periodForm.value.id) {
      data.id = periodForm.value.id
      await periodApi.update(data)
      ElMessage.success('修改成功')
    } else {
      await periodApi.add(data)
      ElMessage.success('记录成功')
    }
    await fetchPeriodHistory()
    showPeriodDialog.value = false
  } catch (error) {
    console.error('保存生理期记录失败:', error)
    ElMessage.error('保存失败')
  }
}

const editPeriod = (item) => {
  periodForm.value = { ...item }
  showPeriodDialog.value = true
}

const deletePeriod = async (id) => {
  if (!confirm('确定要删除这条记录吗？')) return
  try {
    await periodApi.delete(id)
    ElMessage.success('删除成功')
    await fetchPeriodHistory()
  } catch (error) {
    console.error('删除生理期记录失败:', error)
    ElMessage.error('删除失败')
  }
}

// 药品清单按用户隔离存储（本地模式无后端持久化，直接存 localStorage）
const medicineKey = () => `medicineList:${getCurrentUserId()}`
const medicineList = ref(JSON.parse(localStorage.getItem(medicineKey()) || '[{"id": 1, "name": "感冒药", "spec": "10mg*30片", "expiryDate": "2024-12-31", "dosage": "每日3次，每次1片", "remark": ""}, {"id": 2, "name": "维生素C", "spec": "500mg*60粒", "expiryDate": "2024-06-30", "dosage": "每日1粒", "remark": ""}, {"id": 3, "name": "降压药", "spec": "5mg*28片", "expiryDate": "2024-03-15", "dosage": "每日1次，每次1片", "remark": ""}]'))

const saveMedicineList = () => {
  localStorage.setItem(medicineKey(), JSON.stringify(medicineList.value))
}

const showMedicineDialog = ref(false)
const medicineForm = ref({
  id: null,
  name: '',
  spec: '',
  expiryDate: '',
  dosage: '',
  remark: ''
})

const getExpiryClass = (expiryDate) => {
  const today = new Date()
  const expiry = new Date(expiryDate)
  const diffDays = Math.floor((expiry - today) / (1000 * 60 * 60 * 24))
  if (diffDays <= 0) return 'status-expired'
  if (diffDays <= 30) return 'status-warning'
  return 'status-normal'
}

const getExpiryText = (expiryDate) => {
  const today = new Date()
  const expiry = new Date(expiryDate)
  const diffDays = Math.floor((expiry - today) / (1000 * 60 * 60 * 24))
  if (diffDays <= 0) return '已过期'
  if (diffDays <= 30) return `${diffDays}天后过期`
  return '正常'
}

const saveMedicine = () => {
  if (!medicineForm.value.name) {
    ElMessage.warning('请输入药品名称')
    return
  }
  if (medicineForm.value.id) {
    const index = medicineList.value.findIndex(item => item.id === medicineForm.value.id)
    if (index !== -1) {
      medicineList.value[index] = { ...medicineForm.value }
    }
    ElMessage.success('修改成功')
  } else {
    const newItem = {
      ...medicineForm.value,
      id: Date.now()
    }
    medicineList.value.unshift(newItem)
    ElMessage.success('添加成功')
  }
  saveMedicineList()
  showMedicineDialog.value = false
}

const editMedicine = (item) => {
  medicineForm.value = { ...item }
  showMedicineDialog.value = true
}

const openAddMedicineDialog = () => {
  medicineForm.value = {
    id: null,
    name: '',
    spec: '',
    expiryDate: '',
    dosage: '',
    remark: ''
  }
  showMedicineDialog.value = true
}

const deleteMedicine = (id) => {
  if (!confirm('确定要删除这个药品吗？')) return
  medicineList.value = medicineList.value.filter(item => item.id !== id)
  saveMedicineList()
  ElMessage.success('删除成功')
}

const medicalActiveTab = ref('exam')

const medicalList = ref([])
const medicalRecords = ref([])

const showMedicalDialog = ref(false)
const medicalForm = ref({
  id: null,
  title: '',
  examDate: '',
  hospital: '',
  summary: '',
  followUpDate: '',
  fileName: '',
  filePath: '',
  fileType: ''
})

const selectedFile = ref(null)
const uploadRef = ref(null)

const showPreviewDialog = ref(false)
const previewItem = ref(null)

const handleFileChange = (file) => {
  selectedFile.value = file.raw
  medicalForm.value.fileName = file.name
}

const handleExceed = () => {
  ElMessage.warning('只能上传一个文件')
}

const getFileUrl = (filePath) => {
  if (!filePath) return ''
  // 本地模式下上传的文件以内联 data URL 形式存储，可直接预览/下载；
  // http(s) 开头的远程地址原样返回
  if (filePath.startsWith('http') || filePath.startsWith('data:')) {
    return filePath
  }
  return `http://localhost:8081${filePath}`
}

const previewFile = (item) => {
  if (!item || !item.filePath) {
    ElMessage.warning('暂无附件可预览')
    return
  }
  previewItem.value = item
  showPreviewDialog.value = true
}

const downloadFile = (item) => {
  if (item.filePath) {
    window.open(getFileUrl(item.filePath), '_blank')
  }
}

const fetchMedicalList = async () => {
  try {
    medicalList.value = await medicalExamApi.list()
  } catch (error) {
    console.error('获取体检报告失败:', error)
    ElMessage.error('体检报告加载失败')
  }
}

const fetchMedicalRecords = async () => {
  try {
    medicalRecords.value = await medicalRecordApi.list()
  } catch (error) {
    console.error('获取就医记录失败:', error)
    ElMessage.error('就医记录加载失败')
  }
}

const saveMedical = async () => {
  if (!medicalForm.value.title) {
    ElMessage.warning('请输入报告标题')
    return
  }
  try {
    if (selectedFile.value) {
      const formData = new FormData()
      formData.append('title', medicalForm.value.title)
      formData.append('examDate', medicalForm.value.examDate)
      formData.append('hospital', medicalForm.value.hospital || '')
      formData.append('summary', medicalForm.value.summary || '')
      formData.append('followUpDate', medicalForm.value.followUpDate || '')
      formData.append('file', selectedFile.value)
      
      if (medicalForm.value.id) {
        formData.append('id', medicalForm.value.id)
        await medicalExamApi.updateWithFile(formData)
        ElMessage.success('修改成功')
      } else {
        await medicalExamApi.addWithFile(formData)
        ElMessage.success('添加成功')
      }
    } else {
      const data = {
        title: medicalForm.value.title,
        examDate: medicalForm.value.examDate,
        hospital: medicalForm.value.hospital,
        summary: medicalForm.value.summary,
        followUpDate: medicalForm.value.followUpDate
      }
      if (medicalForm.value.id) {
        data.id = medicalForm.value.id
        await medicalExamApi.update(data)
        ElMessage.success('修改成功')
      } else {
        await medicalExamApi.add(data)
        ElMessage.success('添加成功')
      }
    }
    showMedicalDialog.value = false
    selectedFile.value = null
    await fetchMedicalList()
  } catch (error) {
    console.error('保存体检报告失败:', error)
    ElMessage.error('保存失败')
  }
}

const editMedical = (item) => {
  medicalForm.value = { 
    ...item,
    fileName: item.fileName || '',
    filePath: item.filePath || '',
    fileType: item.fileType || ''
  }
  selectedFile.value = null
  showMedicalDialog.value = true
}

const deleteMedical = async (id) => {
  if (!confirm('确定要删除这份报告吗？')) return
  try {
    await medicalExamApi.delete(id)
    ElMessage.success('删除成功')
    await fetchMedicalList()
  } catch (error) {
    console.error('删除体检报告失败:', error)
    ElMessage.error('删除失败')
  }
}

const showMedicalRecordDialog = ref(false)
const medicalRecordForm = ref({
  id: null,
  diagnosis: '',
  visitDate: '',
  hospital: '',
  doctor: '',
  treatment: '',
  followUpDate: ''
})

const saveMedicalRecord = async () => {
  if (!medicalRecordForm.value.diagnosis) {
    ElMessage.warning('请输入诊断结果')
    return
  }
  try {
    const data = {
      diagnosis: medicalRecordForm.value.diagnosis,
      visitDate: medicalRecordForm.value.visitDate,
      hospital: medicalRecordForm.value.hospital,
      doctor: medicalRecordForm.value.doctor,
      treatment: medicalRecordForm.value.treatment,
      followUpDate: medicalRecordForm.value.followUpDate
    }
    if (medicalRecordForm.value.id) {
      data.id = medicalRecordForm.value.id
      await medicalRecordApi.update(data)
      ElMessage.success('修改成功')
    } else {
      await medicalRecordApi.add(data)
      ElMessage.success('添加成功')
    }
    showMedicalRecordDialog.value = false
    await fetchMedicalRecords()
  } catch (error) {
    console.error('保存就医记录失败:', error)
    ElMessage.error('保存失败')
  }
}

const editMedicalRecord = (item) => {
  medicalRecordForm.value = { ...item }
  showMedicalRecordDialog.value = true
}

const deleteMedicalRecord = async (id) => {
  if (!confirm('确定要删除这条就医记录吗？')) return
  try {
    await medicalRecordApi.delete(id)
    ElMessage.success('删除成功')
    await fetchMedicalRecords()
  } catch (error) {
    console.error('删除就医记录失败:', error)
    ElMessage.error('删除失败')
  }
}

onMounted(async () => {
  await loadCheckinItems()
  await loadTodayCheckin()
  await loadCheckinHistory()
  await loadCheckinStats()
  await fetchMedicalList()
  await fetchMedicalRecords()
  await fetchPeriodHistory()
})

watch(activeTab, (newTab) => {
  localStorage.setItem('healthActiveTab', newTab)
})
</script>

<style scoped>
.health-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 26px;
  font-weight: 600;
  color: #4A4039;
}

.health-tabs {
  background: transparent;
}

.health-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
}

.health-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.health-tabs :deep(.el-tabs__item) {
  padding: 12px 24px;
  font-size: 15px;
  font-weight: 500;
  color: #6D635A;
  background: #fff;
  border-radius: 8px 8px 0 0;
  margin-right: 8px;
}

.health-tabs :deep(.el-tabs__item.is-active) {
  color: #6B5A7C;
  background: rgba(184, 160, 196, 0.1);
}

.health-tabs :deep(.el-tabs__content) {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.checkin-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.checkin-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.checkin-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #fafafa;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.checkin-card:hover {
  background: #f5f5f5;
}

.checkin-card.checked {
  background: rgba(184, 160, 196, 0.1);
  border-color: rgba(184, 160, 196, 0.3);
}

.checkin-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.water-icon {
  background: linear-gradient(135deg, rgba(107, 138, 196, 0.2) 0%, rgba(155, 180, 220, 0.1) 100%);
  color: #6B8AC4;
}

.sleep-icon {
  background: linear-gradient(135deg, rgba(130, 110, 160, 0.2) 0%, rgba(160, 140, 190, 0.1) 100%);
  color: #826EA0;
}

.exercise-icon {
  background: linear-gradient(135deg, rgba(107, 196, 138, 0.2) 0%, rgba(155, 215, 180, 0.1) 100%);
  color: #6BC48A;
}

.weight-icon {
  background: linear-gradient(135deg, rgba(245, 166, 35, 0.2) 0%, rgba(255, 190, 100, 0.1) 100%);
  color: #C49A4C;
}

.meal-icon {
  background: linear-gradient(135deg, rgba(212, 181, 160, 0.3) 0%, rgba(196, 154, 124, 0.15) 100%);
  color: #C49A7C;
}

.checkin-info {
  flex: 1;
}

.checkin-title {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
  margin-bottom: 4px;
}

.checkin-desc {
  font-size: 13px;
  color: #998F83;
}

.checkin-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #6BC46B;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.checkin-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  padding: 24px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #6B5A7C;
}

.stat-label {
  font-size: 14px;
  color: #998F83;
}

.checkin-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.manage-items-list {
  max-height: 400px;
  overflow-y: auto;
}

.manage-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.manage-item:last-child {
  border-bottom: none;
}

.manage-item-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.manage-item-name {
  flex: 1;
  font-size: 15px;
  color: #4A4039;
}

.manage-item-actions {
  display: flex;
  gap: 8px;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: #eee;
}

.period-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.period-top {
  display: flex;
  gap: 24px;
}

.period-calendar {
  flex: 1;
  background: #fafafa;
  border-radius: 16px;
  padding: 20px;
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.calendar-title {
  font-size: 18px;
  font-weight: 600;
  color: #4A4039;
}

.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.calendar-weekday {
  text-align: center;
  font-size: 13px;
  color: #998F83;
  padding: 8px;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  font-size: 14px;
  color: #4A4039;
  cursor: pointer;
  transition: all 0.2s;
}

.calendar-day.empty {
  background: transparent;
  cursor: default;
}

.calendar-day:hover:not(.empty) {
  background: rgba(184, 160, 196, 0.1);
}

.calendar-day.period {
  background: rgba(240, 155, 155, 0.3);
  color: #E05050;
}

.calendar-day.predicted {
  background: rgba(255, 200, 100, 0.2);
  color: #C49A4C;
}

.calendar-day.today {
  background: #B8A0C4;
  color: #fff;
}

.calendar-day.selected {
  background: #6B5A7C;
  color: #fff;
}

.calendar-day.checked {
  background: rgba(184, 160, 196, 0.15);
  color: #6B5A7C;
}

.checkin-calendar {
  background: #fafafa;
  border-radius: 16px;
  padding: 20px;
}

.calendar-grid-container {
  position: relative;
}

.streak-lines-svg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 10;
}

.streak-label {
  font-size: 10px;
  fill: #6B5A7C;
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.8);
}

.checkin-calendar .calendar-grid {
  gap: 4px;
  position: relative;
  z-index: 20;
}

.checkin-calendar .calendar-day {
  position: relative;
  padding: 4px;
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-size: 13px;
  color: #4A4039;
  cursor: pointer;
  transition: all 0.2s;
}

.checkin-calendar .calendar-day.empty {
  background: transparent;
  cursor: default;
}

.checkin-calendar .calendar-day:hover:not(.empty) {
  background: rgba(184, 160, 196, 0.1);
}

.checkin-calendar .calendar-day.today {
  background: #B8A0C4;
  color: #fff;
}

.checkin-calendar .calendar-day.checked:not(.today) {
  background: rgba(184, 160, 196, 0.1);
}

.day-indicators {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
  margin-top: 2px;
  justify-content: center;
}

.indicator-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.calendar-legend {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid rgba(212, 181, 160, 0.15);
}

.legend-title {
  font-size: 13px;
  color: #998F83;
  font-weight: 500;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #6D635A;
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-dot.water { background: #4A90D9; }
.legend-dot.sleep { background: #6B5A7C; }
.legend-dot.exercise { background: #6BC46B; }
.legend-dot.weight { background: #F5A623; }
.legend-dot.breakfast { background: #FFB6C1; }
.legend-dot.lunch { background: #FFA07A; }
.legend-dot.dinner { background: #98D8C8; }

.legend-streak {
  width: 24px;
  height: 4px;
  background: linear-gradient(90deg, #6BC46B 0%, #B8A0C4 100%);
  border-radius: 2px;
}

.checkin-chart {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
}

.chart-bars {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 150px;
  padding-bottom: 8px;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.bar-container {
  position: relative;
  width: 36px;
  height: 100px;
  background: #f0f0f0;
  border-radius: 18px;
  overflow: hidden;
  display: flex;
  align-items: flex-end;
}

.bar-fill {
  width: 100%;
  border-radius: 18px;
  transition: height 0.3s ease;
}

.bar-fill.water {
  background: linear-gradient(180deg, #67C23A, #85CE61);
}

.bar-fill.sleep {
  background: linear-gradient(180deg, #909399, #C0C4CC);
}

.bar-fill.exercise {
  background: linear-gradient(180deg, #E6A23C, #F5C87A);
}

.bar-fill.weight {
  background: linear-gradient(180deg, #F56C6C, #F89898);
}

.bar-fill.breakfast {
  background: linear-gradient(180deg, #409EFF, #66B1FF);
}

.bar-fill.lunch {
  background: linear-gradient(180deg, #67C23A, #85CE61);
}

.bar-fill.dinner {
  background: linear-gradient(180deg, #909399, #C0C4CC);
}

.bar-icon {
  position: absolute;
  top: -24px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 20px;
  color: #998F83;
  transition: color 0.3s;
}

.bar-icon.checked {
  color: #6B5A7C;
}

.bar-label {
  font-size: 12px;
  color: #6D635A;
}

.period-info {
  width: 280px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #fafafa;
  border-radius: 12px;
}

.info-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: rgba(184, 160, 196, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #B8A0C4;
  font-size: 18px;
}

.info-content {
  flex: 1;
}

.info-title {
  font-size: 13px;
  color: #998F83;
  margin-bottom: 4px;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
}

.record-btn {
  margin-top: 8px;
}

.period-history {
  background: #fafafa;
  border-radius: 16px;
  padding: 20px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.history-title {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
  margin: 0;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
}

.history-date {
  font-size: 14px;
  font-weight: 500;
  color: #4A4039;
}

.history-date .arrow {
  margin: 0 8px;
  color: #998F83;
}

.history-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  margin-left: 20px;
}

.pain-tag {
  padding: 2px 10px;
  border-radius: 8px;
  font-size: 12px;
}

.pain-tag.none {
  background: rgba(107, 196, 107, 0.15);
  color: #6BC46B;
}

.pain-tag.light {
  background: rgba(255, 200, 100, 0.2);
  color: #C49A4C;
}

.pain-tag.medium {
  background: rgba(240, 155, 155, 0.2);
  color: #E05050;
}

.pain-tag.severe {
  background: rgba(200, 80, 80, 0.2);
  color: #C85050;
}

.history-remark {
  font-size: 13px;
  color: #6D635A;
}

.history-actions {
  display: flex;
  gap: 4px;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.content-title {
  font-size: 18px;
  font-weight: 600;
  color: #4A4039;
}

.medicine-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.medicine-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #fafafa;
  border-radius: 14px;
}

.medicine-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: rgba(107, 196, 138, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6BC48A;
  font-size: 24px;
}

.medicine-info {
  flex: 1;
}

.medicine-name {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
  margin-bottom: 4px;
}

.medicine-spec {
  font-size: 13px;
  color: #998F83;
  margin-bottom: 8px;
}

.medicine-meta {
  display: flex;
  gap: 20px;
}

.meta-item {
  font-size: 12px;
  color: #6D635A;
}

.medicine-status {
  padding: 4px 12px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 500;
}

.status-normal {
  background: rgba(107, 196, 107, 0.15);
  color: #6BC46B;
}

.status-warning {
  background: rgba(255, 200, 100, 0.2);
  color: #C49A4C;
}

.status-expired {
  background: rgba(240, 155, 155, 0.2);
  color: #E05050;
}

.medicine-actions {
  display: flex;
  gap: 8px;
}

.medical-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.medical-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #fafafa;
  border-radius: 14px;
}

.medical-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: rgba(107, 138, 196, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6B8AC4;
  font-size: 24px;
}

.medical-info {
  flex: 1;
}

.medical-title {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
  margin-bottom: 4px;
}

.medical-date {
  font-size: 13px;
  color: #998F83;
  margin-bottom: 6px;
}

.medical-summary {
  font-size: 14px;
  color: #6D635A;
  line-height: 1.5;
}

.medical-actions {
  display: flex;
  gap: 8px;
}

.file-preview {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}

.file-name {
  color: #998F83;
  font-size: 13px;
}

.current-file {
  color: #6BC48A;
  font-size: 13px;
  margin-top: 4px;
}

.preview-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}

.preview-image {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
}

.preview-pdf {
  width: 100%;
}

.preview-other {
  text-align: center;
  color: #998F83;
}

.preview-other p {
  margin-bottom: 16px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 20px;
  color: #998F83;
  gap: 16px;
}

.empty-icon {
  font-size: 48px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 15px;
}

@media (max-width: 1024px) {
  .checkin-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .period-content {
    flex-direction: column;
  }
  
  .period-info {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .checkin-grid {
    grid-template-columns: 1fr;
  }
  
  .checkin-stats {
    flex-direction: column;
    gap: 16px;
  }
  
  .stat-divider {
    width: 100%;
    height: 1px;
  }
}
</style>
