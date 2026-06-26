package utility

import (
	"fmt"
	"log"
	"os"
	"path/filepath"
)

type FileUtil struct {
}

/* create file under directory */
func (util FileUtil) DirCreate(p string) (*os.File, error) {
	file, err := os.Open(p)
	if file == nil {
		if err := os.MkdirAll(filepath.Dir(p), 0777); err != nil {
			return nil, err
		}
		return os.Create(p)
	}
	defer file.Close()
	return file, err
}

// create application log file
func ApplicationLog() {
	var util FileUtil
	//server log setup
	path := os.Getenv("LOG_PATH")
	filePath, err := util.DirCreate(path)
	if filePath == nil {
		log.Print("ERROR: error creating log file under /var/kline.", err)
		return
	}
	file, err := os.OpenFile(path, os.O_CREATE|os.O_APPEND|os.O_WRONLY, 0666)
	if err != nil {
		log.Print("ERROR: error opening application log :", err)
		return
	}
	fileInfo, err := file.Stat()
	if err != nil {
		log.Print(err)
	}
	// Size must not exceed 1 MB
	// Convert the KB to MegaBytes (1 MB = 1024 KBytes)
	fileSizeInKB := fileInfo.Size() / int64(1024)
	fmt.Println("File Size is ", fileSizeInKB, "KB")
	/* //for copying another log file
	if fileSizeInMB >= 1024 {
		input, err := ioutil.ReadFile(path)
		if err != nil {
			fmt.Println(err)
			return
		}
		err = ioutil.WriteFile(path, input, 0666)
		if err != nil {
			log.Print("ERROR: error creating new application log file :", err)
			fmt.Println("Error creating", path)
			fmt.Println(err)
			return
		}
	}
	*/
	log.SetOutput(file)
	log.Println("test")
}
