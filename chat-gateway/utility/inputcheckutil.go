package utility

import (
	"regexp"
	"strconv"
	"unicode"
)

const (
	TB = 1000000000000
	GB = 1000000000
	MB = 1000000
	KB = 1000
)

//this
type InputCheckUtil struct {
}

//return true if zero length
func (util InputCheckUtil) IsValidRequiredField(field string) bool {
	return len(field) > 0
}

//return true if field size match the min and max size
func (util InputCheckUtil) IsValidSize(field string, min int, max int) bool {
	return (len(field) >= min && len(field) <= max)
}

//return false if invalid email
func (util InputCheckUtil) IsValidEmailAddress(mail string) bool {
	reg := regexp.MustCompile("^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$")
	return reg.MatchString(mail)
}

//return false if invalid phone
func (util InputCheckUtil) IsValidPhone(phone string) bool {
	reg := regexp.MustCompile(`^(?:(?:\(?(?:00|\+)([1-4]\d\d|[1-9]\d?)\)?)?[\-\.\ \\\/]?)?((?:\(?\d{1,}\)?[\-\.\ \\\/]?){0,})(?:[\-\.\ \\\/]?(?:#|ext\.?|extension|x)[\-\.\ \\\/]?(\d+))?$`)
	return reg.MatchString(phone)
}

/*
return false if invalid password
// upp: at least one upper case letter.
// low: at least one lower case letter.
// num: at least one digit.
// sym: at least one special character.
// No empty string or whitespace.
*/
func (util InputCheckUtil) IsValidPassword(password string) bool {
	var upp, low, num, sym bool

	for _, char := range password {
		switch {
		case unicode.IsUpper(char):
			upp = true
		case unicode.IsLower(char):
			low = true
		case unicode.IsNumber(char):
			num = true
		case unicode.IsPunct(char) || unicode.IsSymbol(char):
			sym = true
		default:
			return false
		}
	}
	if !upp || !low || !num || !sym {
		return false
	}
	return true
}

/*
return false if invalid password
// num: all must be digits
// len: 6 digits characters
*/
func (util InputCheckUtil) IsValidOTP(opt_code string) bool {
	var num bool
	for _, char := range opt_code {
		if unicode.IsNumber(char) {
			num = true
		} else {
			num = false
			break
		}
	}
	if !num || !(len(opt_code) == 6) {
		return false
	}
	return true
}

/*
return false if image size is greater than 2 MB
*/
func (util InputCheckUtil) IsValidImage(img []byte) bool {
	size := (len(img) / MB)
	if size > 2 {
		return false
	} else {
		return true
	}
}

/*
return false if video size is greater than 30 MB
*/
func (util InputCheckUtil) IsValidVideoSize(vdo []byte) bool {
	size := (len(vdo) / MB)
	if size > 30 {
		return false
	} else {
		return true
	}
}

/*
return false if audio size is greater than 1 MB
*/
func (util InputCheckUtil) IsValidAudioSize(vdo []byte) bool {
	size := (len(vdo) / MB)
	if size > 1 {
		return false
	} else {
		return true
	}
}

/*
return false if text size is greater than 500 characters
*/
func (util InputCheckUtil) IsValidTextSize(vdo []byte) bool {
	size := string(vdo)
	if len(size) > 500 {
		return false
	} else {
		return true
	}
}

/*
return false if text size is greater than 10 MB
*/
func (util InputCheckUtil) IsValidFileSize(file []byte) bool {
	size := (len(file) / MB)
	if size > 10 {
		return false
	} else {
		return true
	}
}

/* Image File extension Check */
func IsImageFileTypeValid(ext string) bool {
	switch ext {
	case ".jpeg", ".jpg", ".gif", ".png":
		return true
	default:
		return false
	}
}

/* check for all id  */
func (util InputCheckUtil) IsValidID(id string) bool {
	_, err := strconv.ParseInt(id, 10, 64)
	if err != nil {
		return false
	} else {
		return true
	}
}
