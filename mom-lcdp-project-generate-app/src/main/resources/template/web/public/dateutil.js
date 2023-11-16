//Create By JFUI Engine ver 3.0.1 2019-09-18 09:25:21
var DateUtil = new Date();
Date.prototype.toDateString = function(A, B) {
	if (B != "/") {
		B = "-"
	}
	A = this.toDate(A);
	return A.getFullYear() + B + (A.getMonth() + 1) + B + A.getDate()
}
	;
Date.prototype.toDateTimeString = function(A, B) {
	if (B != "/") {
		B = "-"
	}
	A = this.toDate(A);
	return A.getFullYear() + B + (A.getMonth() + 1) + B + A.getDate() + " " + A.getHours() + ":" + A.getMinutes() + ":" + A.getSeconds()
}
	;
Date.prototype.isYearFirstDay = function(A) {
	A = this.toDate(A);
	if (A.getMonth() == 0 && A.getDate() == 1) {
		return true
	} else {
		return false
	}
}
	;
Date.prototype.isHalfYearFirstDay = function(A) {
	A = this.toDate(A);
	if (A.getMonth() == 0 && A.getDate() == 1) {
		return true
	}
	if (A.getMonth() == 6 && A.getDate() == 1) {
		return true
	} else {
		return false
	}
}
	;
Date.prototype.isYearLastDay = function(A) {
	A = this.toDate(A);
	if (A.getMonth() == 11 && A.getDate() == 31) {
		return true
	} else {
		return false
	}
}
	;
Date.prototype.isQuarterFirstDay = function(A) {
	A = this.toDate(A);
	if (A.getMonth() == 0 && A.getDate() == 1) {
		return true
	} else {
		if (A.getMonth() == 3 && A.getDate() == 1) {
			return true
		} else {
			if (A.getMonth() == 6 && A.getDate() == 1) {
				return true
			} else {
				if (A.getMonth() == 9 && A.getDate() == 1) {
					return true
				} else {
					return false
				}
			}
		}
	}
}
	;
Date.prototype.getQuarterFirstDay = function(A) {
	A = this.toDate(A);
	var B = "";
	if (A.getMonth() >= 10) {
		B = "10"
	} else {
		if (A.getMonth() >= 7) {
			B = "07"
		} else {
			if (A.getMonth() >= 4) {
				B = "04"
			} else {
				if (A.getMonth() >= 1) {
					B = "01"
				}
			}
		}
	}
	return A.getFullYear() + "-" + B + "-01"
}
	;
Date.prototype.isQuarterLastDay = function(A) {
	A = this.toDate(A);
	if (A.getMonth() == 2 && A.getDate() == 31) {
		return true
	} else {
		if (A.getMonth() == 5 && A.getDate() == 30) {
			return true
		} else {
			if (A.getMonth() == 8 && A.getDate() == 30) {
				return true
			} else {
				if (A.getMonth() == 11 && A.getDate() == 31) {
					return true
				} else {
					return false
				}
			}
		}
	}
}
	;
Date.prototype.getQuarterLastDay = function(A) {
	A = this.toDate(A);
	var B = "";
	if (A.getMonth() >= 10) {
		B = "-12-31"
	} else {
		if (A.getMonth() >= 7) {
			B = "-09-30"
		} else {
			if (A.getMonth() >= 4) {
				B = "-06-30"
			} else {
				if (A.getMonth() >= 1) {
					B = "-01-31"
				}
			}
		}
	}
	return A.getFullYear() + B
}
	;
Date.prototype.isMonthLastDay = function(A) {
	A = this.toDate(A);
	month = A.getMonth();
	year = A.getFullYear();
	day = A.getDate() + 1;
	A = this.toDate(year + "/" + (month + 1) + "/" + day);
	if (A.getMonth() != month) {
		return true
	} else {
		return false
	}
}
	;
Date.prototype.isMonthFirstDay = function(A) {
	A = this.toDate(A);
	if (A.getDate() == 1) {
		return true
	}
	return false
}
	;
Date.prototype.getWeekFirstDate = function(A) {
	A = this.toDate(A);
	day = this.getIntDayInWeek(A);
	alert(this.Format(A, "yyyy-MM-dd"));
	if (day != 1) {
		day--;
		A.setDate(A.getDate() - day)
	}
	return this.Format(A, "yyyy-MM-dd")
}
	;
Date.prototype.getWeekLastDate = function(A) {
	A = this.toDate(A);
	day = this.getIntDayInWeek(A);
	alert(this.Format(A, "yyyy-MM-dd"));
	if (day != 0) {
		day = 7 - day;
		A.setDate(A.getDate() + day)
	}
	return this.Format(A, "yyyy-MM-dd")
}
	;
Date.prototype.getNowDateWithFormat = function(A) {
	date = new Date();
	return this.Format(date, A)
}
	;
Date.prototype.getStrThisTime = function() {
	return this.getNowDateWithFormat("yyyy-MM-dd hh:mm:ss")
}
	;
Date.prototype.getStrThisMonth = function() {
	return this.getNowDateWithFormat("MM")
}
	;
Date.prototype.getStrThisYear = function() {
	return this.getNowDateWithFormat("yyyy")
}
	;
Date.prototype.getDateTimeToChinese = function() {
	date = this.toDate(this.getNowDateWithFormat("yyyy-MM-dd hh:mm:ss"));
	return date.toLocaleString()
}
	;
Date.prototype.getDayToChinese = function() {
	date = this.getDateTimeToChinese();
	date = date.substring(0, date.indexOf(" "));
	return date
}
	;
Date.prototype.getOneOfYearMonthDate = function(A, B) {
	A = this.toDate(A);
	B = B.toLowerCase();
	switch (B) {
		case "y":
			return A.getFullYear();
		case "m":
			return A.getMonth() + 1;
		case "d":
			return A.getDate()
	}
}
	;
Date.prototype.dateDiff = function(B, A) {
	B = this.toDate(B);
	A = this.toDate(A);
	date = (B - A) / (3600 * 1000 * 24);
	return date
}
	;
Date.prototype.dateAdd = function(B, C, A) {
	B = this.toDate(B);
	switch (A) {
		case "y":
			B.setFullYear(B.getFullYear() + C);
			break;
		case "q":
			B.setMonth(B.getMonth() + C * 3);
			break;
		case "M":
			B.setMonth(B.getMonth() + C);
			break;
		case "w":
			B.setDate(B.getDate() + C * 7);
			break;
		case "d":
			B.setDate(B.getDate() + C);
			break;
		case "h":
			B.setHours(B.getHours() + C);
			break;
		case "m":
			B.setMinutes(B.getMinutes() + C);
			break;
		case "s":
			B.setSeconds(B.getSeconds() + C);
			break;
		default:
			B.setDate(B.getDate() + C)
	}
	return B
}
	;
Date.prototype.getDayCountInMonth = function(B, C) {
	B = parseInt(B);
	C = parseInt(C);
	var A = 31;
	if ((C == 4 || C == 6 || C == 9 || C == 11) && A == 31) {
		A = 30
	}
	if (C == 2) {
		if (this.isLeapYear(B + "/" + C + "/" + 1)) {
			A = 29
		} else {
			A = 28
		}
	}
	return A
}
	;
Date.prototype.isLeapYear = function(A) {
	A = parseInt(A);
	if (A + "" == "undefined" || A + "" == "null" || A + "" == "") {
		return false
	}
	A = parseInt(A);
	var B = false;
	if ((A % 4 == 0 && A % 100 != 0) || A % 400 == 0) {
		B = true
	}
	return B
}
	;
Date.prototype.getMonthLastDay = function(B, C, A) {
	if (A != "/") {
		A = "-"
	}
	iDay = this.getDayCountInMonth(B.iMonth);
	return B + A + C + A + iDay
}
	;
Date.prototype.compareDate = function(B, A) {
	B = this.toDate(B);
	A = this.toDate(A);
	var C = B.getTime() - A.getTime();
	if (C > 0) {
		return 1
	} else {
		if (C == 0) {
			return 0
		} else {
			return -1
		}
	}
}
	;
Date.prototype.getHolidayDays = function(C, A) {
	C = this.toDate(C);
	A = this.toDate(A);
	var B = 0;
	while (C <= A) {
		if (C.getDay() == 0 || C.getDay() == 6) {
			B++
		}
		C = new Date(C.getYear() + "/" + (C.getMonth() + 1) + "/" + (C.getDate() + 1))
	}
	return B
}
	;
Date.prototype.format = function(B, A) {
	B = this.toDate(B);
	var C = A;
	C = C.replace(/yyyy|YYYY/, B.getFullYear());
	C = C.replace(/yy|YY/, (B.getYear() % 100) > 9 ? (B.getYear() % 100).toString() : "0" + (B.getYear() % 100));
	C = C.replace(/MM/, B.getMonth() >= 9 ? (B.getMonth() + 1) : ("0" + (B.getMonth() + 1)));
	C = C.replace(/M/g, B.getMonth());
	C = C.replace(/dd|DD/, B.getDate() > 9 ? B.getDate().toString() : "0" + B.getDate());
	C = C.replace(/d|D/g, B.getDate());
	C = C.replace(/hh|HH/, B.getHours() > 9 ? B.getHours().toString() : "0" + B.getHours());
	C = C.replace(/h|H/g, B.getHours());
	C = C.replace(/mm/, B.getMinutes() > 9 ? B.getMinutes().toString() : "0" + B.getMinutes());
	C = C.replace(/m/g, B.getMinutes());
	C = C.replace(/ss|SS/, B.getSeconds() > 9 ? B.getSeconds().toString() : "0" + B.getSeconds());
	C = C.replace(/s|S/g, B.getSeconds());
	return C
}
	;
Date.prototype.toDate = function(A) {
	if (typeof (A) != "object" && A.constructor != Date) {
		return new Date(A.replace(/-/g, "/"))
	} else {
		return A
	}
}
	;
Date.prototype.convertToDateString = function(A, B) {
	if (B != "/") {
		B = "-"
	}
	A = this.toDate(A);
	return A.toDateString(A, B)
}
	;
Date.prototype.convertToDateTimeString = function(A, B) {
	if (B != "/") {
		B = "-"
	}
	A = this.toDate(A);
	return A.toDateTimeString(A, B)
}
	;
Date.prototype.getIntDayInWeek = function(A) {
	A = this.toDate(A);
	return A.getDay()
}
	;
Date.prototype.getStrDayInWeek = function(B, C) {
	B = this.toDate(B);
	var A = B.getDay();
	if (C == 1) {
		if (A == 1) {
			return "星期一"
		}
		if (A == 2) {
			return "星期二"
		}
		if (A == 3) {
			return "星期三"
		}
		if (A == 4) {
			return "星期四"
		}
		if (A == 5) {
			return "星期五"
		}
		if (A == 6) {
			return "星期六"
		}
		if (A == 0) {
			return "星期日"
		}
	} else {
		if (A == 1) {
			return "MONDAY"
		}
		if (A == 2) {
			return "TUESDAY"
		}
		if (A == 3) {
			return "WEDNESDAY"
		}
		if (A == 4) {
			return "THURSDAY"
		}
		if (A == 5) {
			return "FRIDAY"
		}
		if (A == 6) {
			return "SATURDAY"
		}
		if (A == 0) {
			return "SUNDAY"
		}
	}
	return "需要转换的日期可能有错"
}
	;
var LunarDaysOfMonth = new Array(54440, 54432, 55888, 23208, 22176, 43736, 9680, 37584, 51544, 43344, 46240, 46416, 46416, 21928, 19360, 42416, 21176, 21168, 43312, 29864, 27296, 44368, 19880, 19296, 38256, 42208, 53856, 59696, 54576, 23200, 27472, 38608, 19176, 19152, 42192, 53848, 53840, 54560, 55968, 46496, 22224, 19160, 18864, 42168, 42160, 43600, 46376, 27936, 44448, 21936);
var LunarLeapYear = new Array(64, 2, 7, 0, 80, 4, 9, 0, 96, 4, 0, 32, 96, 5, 0, 48, 176, 6, 0, 80, 2, 7, 0, 80, 3);
Date.prototype.getLunarDateString = function(A) {
	A = this.toDate(A);
	var E;
	var H;
	var G;
	var J;
	var F = false;
	var B = 1000 * 60;
	var D = B * 60;
	var C = D * 24;
	var I = Math.round(A.getTime() / C) - 11323;
	if (I < 23) {
		iYear = 2000;
		G = 12;
		J = I + 7
	} else {
		I = I - 23;
		H = 2001;
		G = 1;
		J = 1;
		E = this.lunarYearDays(H);
		while (I >= E) {
			I -= E;
			H++;
			E = this.lunarYearDays(H)
		}
		E = this.lunarMonthDays(H, G) & 65535;
		while (I >= E) {
			I -= E;
			if (G == this.getLeapMonth(H)) {
				E = this.lunarMonthDays(H, G) >> 16;
				if (I < E) {
					F = (E > 0) ? true : false;
					break
				}
				I = I - E
			}
			G++;
			E = this.lunarMonthDays(H, G) & 65535
		}
		J += I
	}
	return this.formatLunarMonth(G) + this.formatLunarDay(J)
}
	;
Date.prototype.getLeapMonth = function(A) {
	var B = LunarLeapYear[(A - 2001) >> 1];
	return (((A - 2001) & 1) == 0) ? (B >> 4) : (B & 15)
}
	;
Date.prototype.lunarMonthDays = function(A, C) {
	var B;
	var E;
	var D;
	B = 0;
	E = 29;
	D = 16 - C;
	if ((C > this.getLeapMonth(A)) && (this.getLeapMonth(A) > 0)) {
		D--
	}
	if ((LunarDaysOfMonth[A - 2001] & (1 << D)) > 0) {
		E++
	}
	if (C == this.getLeapMonth(A)) {
		B = ((LunarDaysOfMonth[A - 2001] & (1 << (D - 1))) > 0) ? 30 : 29
	}
	return E + (B << 16)
}
	;
Date.prototype.lunarYearDays = function(A) {
	var D;
	var C;
	D = 0;
	for (var B = 1; B <= 12; B++) {
		C = this.lunarMonthDays(A, B);
		D = D + ((C >> 16) & 65535);
		D = D + (C & 65535)
	}
	return D
}
	;
Date.prototype.formatLunarYear = function(A) {
	var D = new String("甲乙丙丁戊己庚辛壬癸");
	var C = new String("子丑寅卯辰巳午未申酉戌亥");
	var B;
	B = D.substr((A - 4) % 10, 1);
	B = B + C.substr((A - 4) % 12, 1);
	return B + "年"
}
	;
Date.prototype.formatLunarMonth = function(A) {
	var B = new String("正二三四五六七八九十");
	var C;
	if (A <= 10) {
		C = B.substr(A - 1, 1)
	} else {
		if (A == 11) {
			C = "十一"
		} else {
			C = "十二"
		}
	}
	return C + "月"
}
	;
Date.prototype.formatLunarDay = function(C) {
	var D = new String("初十廿三");
	var B = new String("一二三四五六七八九十");
	var A;
	if ((C != 20) && (C != 30)) {
		A = D.substr((C - 1) / 10, 1) + B.substr((C - 1) % 10, 1)
	} else {
		if (C != 20) {
			A = D.substr(C / 10, 1) + "十"
		} else {
			A = "二十"
		}
	}
	return A
}
