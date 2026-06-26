package websocket

import (
	"fmt"
	"log"
	"net/http"

	"github.com/gorilla/websocket"
)

var clients = make(map[*websocket.Conn]bool)
var broadcast = make(chan Message)
var upgrader = websocket.Upgrader{}

type Message struct {
	//Message string `json:"message"`
	//Client  string `json:"client"`
	Username string `json:"username"`
	Text     string `json:"text"`
}

type Websocket struct {
}

func (socket Websocket) HandleClients(w http.ResponseWriter, r *http.Request) {
	go BroadcastMessagesToClients()
	websocket, err := upgrader.Upgrade(w, r, nil)
	if err != nil {
		log.Print("error upgrading GET request to awebsocket :: ", err)
	}
	defer websocket.Close()
	clients[websocket] = true
	for {
		var message Message
		// Read in a new message as JSON and map it to a Message object
		err := websocket.ReadJSON(&message)
		if err != nil {
			log.Printf("error occurred while readingmessage : %#v", err)
			delete(clients, websocket)
			break
		}
		// send new message to the channel
		broadcast <- message
	}
}

func (socket Websocket) CloseWebsocket(websocket *websocket.Conn) {
	err := websocket.Close()
	if err != nil {
		fmt.Println("Closing websocket error : ", err.Error())
	}
}

func BroadcastMessagesToClients() {
	for {
		// grab any next message from channel
		message := <-broadcast
		for client := range clients {
			err := client.WriteJSON(message)
			if err != nil {
				log.Printf("error occurred while writing message to client: %#v", err)
				client.Close()
				delete(clients, client)
			}
		}
	}
}
