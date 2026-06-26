package utility

import (
	"log"
	"time"
)

type DateTimeUtil struct {
}

//converts string to timestamp
func (receiver DateTimeUtil) StringToTimestamp(inputDate string) time.Time {
	layout := "2006-01-02T15:04:05.000Z"
	t, err := time.Parse(layout, inputDate)
	if err != nil {
		log.Println("[ERROR]: converting string to timestamp:", err.Error())
	}
	return t
}

//converts timestamp to String
func (receiver DateTimeUtil) TimestampToString(inputDate time.Time) string {
	layout := "2006-01-02 15:04:05"
	strDate := inputDate.Format(layout)
	return strDate
}
