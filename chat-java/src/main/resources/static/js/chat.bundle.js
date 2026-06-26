/*eslint-disable block-scoped-var, id-length, no-control-regex, no-magic-numbers, no-prototype-builtins, no-redeclare, no-shadow, no-var, sort-vars*/
(function(global, factory) { /* global define, require, module */

    /* AMD */ if (typeof define === 'function' && define.amd)
        define(["protobufjs/minimal"], factory);

    /* CommonJS */ else if (typeof require === 'function' && typeof module === 'object' && module && module.exports)
        module.exports = factory(require("protobufjs/minimal"));

})(this, function($protobuf) {
    "use strict";

    // Common aliases
    var $Reader = $protobuf.Reader, $Writer = $protobuf.Writer, $util = $protobuf.util;
    
    // Exported root namespace
    var $root = $protobuf.roots["default"] || ($protobuf.roots["default"] = {});
    
    $root.chat = (function() {
    
        /**
         * Namespace chat.
         * @exports chat
         * @namespace
         */
        var chat = {};
    
        chat.v1 = (function() {
    
            /**
             * Namespace v1.
             * @memberof chat
             * @namespace
             */
            var v1 = {};
    
            v1.ChatMessage = (function() {
    
                /**
                 * Properties of a ChatMessage.
                 * @memberof chat.v1
                 * @interface IChatMessage
                 * @property {string|null} [uid] ChatMessage uid
                 * @property {string|null} [toUid] ChatMessage toUid
                 * @property {string|null} [messageId] ChatMessage messageId
                 * @property {number|null} [receive] ChatMessage receive
                 * @property {string|null} [type] ChatMessage type
                 * @property {google.protobuf.ITimestamp|null} [chatTime] ChatMessage chatTime
                 * @property {string|null} [channelId] ChatMessage channelId
                 */
    
                /**
                 * Constructs a new ChatMessage.
                 * @memberof chat.v1
                 * @classdesc Represents a ChatMessage.
                 * @implements IChatMessage
                 * @constructor
                 * @param {chat.v1.IChatMessage=} [properties] Properties to set
                 */
                function ChatMessage(properties) {
                    if (properties)
                        for (var keys = Object.keys(properties), i = 0; i < keys.length; ++i)
                            if (properties[keys[i]] != null)
                                this[keys[i]] = properties[keys[i]];
                }
    
                /**
                 * ChatMessage uid.
                 * @member {string} uid
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 */
                ChatMessage.prototype.uid = "";
    
                /**
                 * ChatMessage toUid.
                 * @member {string} toUid
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 */
                ChatMessage.prototype.toUid = "";
    
                /**
                 * ChatMessage messageId.
                 * @member {string} messageId
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 */
                ChatMessage.prototype.messageId = "";
    
                /**
                 * ChatMessage receive.
                 * @member {number} receive
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 */
                ChatMessage.prototype.receive = 0;
    
                /**
                 * ChatMessage type.
                 * @member {string} type
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 */
                ChatMessage.prototype.type = "";
    
                /**
                 * ChatMessage chatTime.
                 * @member {google.protobuf.ITimestamp|null|undefined} chatTime
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 */
                ChatMessage.prototype.chatTime = null;
    
                /**
                 * ChatMessage channelId.
                 * @member {string} channelId
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 */
                ChatMessage.prototype.channelId = "";
    
                /**
                 * Creates a new ChatMessage instance using the specified properties.
                 * @function create
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {chat.v1.IChatMessage=} [properties] Properties to set
                 * @returns {chat.v1.ChatMessage} ChatMessage instance
                 */
                ChatMessage.create = function create(properties) {
                    return new ChatMessage(properties);
                };
    
                /**
                 * Encodes the specified ChatMessage message. Does not implicitly {@link chat.v1.ChatMessage.verify|verify} messages.
                 * @function encode
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {chat.v1.IChatMessage} message ChatMessage message or plain object to encode
                 * @param {$protobuf.Writer} [writer] Writer to encode to
                 * @returns {$protobuf.Writer} Writer
                 */
                ChatMessage.encode = function encode(message, writer) {
                    if (!writer)
                        writer = $Writer.create();
                    if (message.uid != null && Object.hasOwnProperty.call(message, "uid"))
                        writer.uint32(/* id 1, wireType 2 =*/10).string(message.uid);
                    if (message.toUid != null && Object.hasOwnProperty.call(message, "toUid"))
                        writer.uint32(/* id 2, wireType 2 =*/18).string(message.toUid);
                    if (message.messageId != null && Object.hasOwnProperty.call(message, "messageId"))
                        writer.uint32(/* id 3, wireType 2 =*/26).string(message.messageId);
                    if (message.receive != null && Object.hasOwnProperty.call(message, "receive"))
                        writer.uint32(/* id 4, wireType 0 =*/32).int32(message.receive);
                    if (message.type != null && Object.hasOwnProperty.call(message, "type"))
                        writer.uint32(/* id 5, wireType 2 =*/42).string(message.type);
                    if (message.chatTime != null && Object.hasOwnProperty.call(message, "chatTime"))
                        $root.google.protobuf.Timestamp.encode(message.chatTime, writer.uint32(/* id 6, wireType 2 =*/50).fork()).ldelim();
                    if (message.channelId != null && Object.hasOwnProperty.call(message, "channelId"))
                        writer.uint32(/* id 7, wireType 2 =*/58).string(message.channelId);
                    return writer;
                };
    
                /**
                 * Encodes the specified ChatMessage message, length delimited. Does not implicitly {@link chat.v1.ChatMessage.verify|verify} messages.
                 * @function encodeDelimited
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {chat.v1.IChatMessage} message ChatMessage message or plain object to encode
                 * @param {$protobuf.Writer} [writer] Writer to encode to
                 * @returns {$protobuf.Writer} Writer
                 */
                ChatMessage.encodeDelimited = function encodeDelimited(message, writer) {
                    return this.encode(message, writer).ldelim();
                };
    
                /**
                 * Decodes a ChatMessage message from the specified reader or buffer.
                 * @function decode
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {$protobuf.Reader|Uint8Array} reader Reader or buffer to decode from
                 * @param {number} [length] Message length if known beforehand
                 * @returns {chat.v1.ChatMessage} ChatMessage
                 * @throws {Error} If the payload is not a reader or valid buffer
                 * @throws {$protobuf.util.ProtocolError} If required fields are missing
                 */
                ChatMessage.decode = function decode(reader, length, error) {
                    if (!(reader instanceof $Reader))
                        reader = $Reader.create(reader);
                    var end = length === undefined ? reader.len : reader.pos + length, message = new $root.chat.v1.ChatMessage();
                    while (reader.pos < end) {
                        var tag = reader.uint32();
                        if (tag === error)
                            break;
                        switch (tag >>> 3) {
                        case 1: {
                                message.uid = reader.string();
                                break;
                            }
                        case 2: {
                                message.toUid = reader.string();
                                break;
                            }
                        case 3: {
                                message.messageId = reader.string();
                                break;
                            }
                        case 4: {
                                message.receive = reader.int32();
                                break;
                            }
                        case 5: {
                                message.type = reader.string();
                                break;
                            }
                        case 6: {
                                message.chatTime = $root.google.protobuf.Timestamp.decode(reader, reader.uint32());
                                break;
                            }
                        case 7: {
                                message.channelId = reader.string();
                                break;
                            }
                        default:
                            reader.skipType(tag & 7);
                            break;
                        }
                    }
                    return message;
                };
    
                /**
                 * Decodes a ChatMessage message from the specified reader or buffer, length delimited.
                 * @function decodeDelimited
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {$protobuf.Reader|Uint8Array} reader Reader or buffer to decode from
                 * @returns {chat.v1.ChatMessage} ChatMessage
                 * @throws {Error} If the payload is not a reader or valid buffer
                 * @throws {$protobuf.util.ProtocolError} If required fields are missing
                 */
                ChatMessage.decodeDelimited = function decodeDelimited(reader) {
                    if (!(reader instanceof $Reader))
                        reader = new $Reader(reader);
                    return this.decode(reader, reader.uint32());
                };
    
                /**
                 * Verifies a ChatMessage message.
                 * @function verify
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {Object.<string,*>} message Plain object to verify
                 * @returns {string|null} `null` if valid, otherwise the reason why it is not
                 */
                ChatMessage.verify = function verify(message) {
                    if (typeof message !== "object" || message === null)
                        return "object expected";
                    if (message.uid != null && message.hasOwnProperty("uid"))
                        if (!$util.isString(message.uid))
                            return "uid: string expected";
                    if (message.toUid != null && message.hasOwnProperty("toUid"))
                        if (!$util.isString(message.toUid))
                            return "toUid: string expected";
                    if (message.messageId != null && message.hasOwnProperty("messageId"))
                        if (!$util.isString(message.messageId))
                            return "messageId: string expected";
                    if (message.receive != null && message.hasOwnProperty("receive"))
                        if (!$util.isInteger(message.receive))
                            return "receive: integer expected";
                    if (message.type != null && message.hasOwnProperty("type"))
                        if (!$util.isString(message.type))
                            return "type: string expected";
                    if (message.chatTime != null && message.hasOwnProperty("chatTime")) {
                        var error = $root.google.protobuf.Timestamp.verify(message.chatTime);
                        if (error)
                            return "chatTime." + error;
                    }
                    if (message.channelId != null && message.hasOwnProperty("channelId"))
                        if (!$util.isString(message.channelId))
                            return "channelId: string expected";
                    return null;
                };
    
                /**
                 * Creates a ChatMessage message from a plain object. Also converts values to their respective internal types.
                 * @function fromObject
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {Object.<string,*>} object Plain object
                 * @returns {chat.v1.ChatMessage} ChatMessage
                 */
                ChatMessage.fromObject = function fromObject(object) {
                    if (object instanceof $root.chat.v1.ChatMessage)
                        return object;
                    var message = new $root.chat.v1.ChatMessage();
                    if (object.uid != null)
                        message.uid = String(object.uid);
                    if (object.toUid != null)
                        message.toUid = String(object.toUid);
                    if (object.messageId != null)
                        message.messageId = String(object.messageId);
                    if (object.receive != null)
                        message.receive = object.receive | 0;
                    if (object.type != null)
                        message.type = String(object.type);
                    if (object.chatTime != null) {
                        if (typeof object.chatTime !== "object")
                            throw TypeError(".chat.v1.ChatMessage.chatTime: object expected");
                        message.chatTime = $root.google.protobuf.Timestamp.fromObject(object.chatTime);
                    }
                    if (object.channelId != null)
                        message.channelId = String(object.channelId);
                    return message;
                };
    
                /**
                 * Creates a plain object from a ChatMessage message. Also converts values to other types if specified.
                 * @function toObject
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {chat.v1.ChatMessage} message ChatMessage
                 * @param {$protobuf.IConversionOptions} [options] Conversion options
                 * @returns {Object.<string,*>} Plain object
                 */
                ChatMessage.toObject = function toObject(message, options) {
                    if (!options)
                        options = {};
                    var object = {};
                    if (options.defaults) {
                        object.uid = "";
                        object.toUid = "";
                        object.messageId = "";
                        object.receive = 0;
                        object.type = "";
                        object.chatTime = null;
                        object.channelId = "";
                    }
                    if (message.uid != null && message.hasOwnProperty("uid"))
                        object.uid = message.uid;
                    if (message.toUid != null && message.hasOwnProperty("toUid"))
                        object.toUid = message.toUid;
                    if (message.messageId != null && message.hasOwnProperty("messageId"))
                        object.messageId = message.messageId;
                    if (message.receive != null && message.hasOwnProperty("receive"))
                        object.receive = message.receive;
                    if (message.type != null && message.hasOwnProperty("type"))
                        object.type = message.type;
                    if (message.chatTime != null && message.hasOwnProperty("chatTime"))
                        object.chatTime = $root.google.protobuf.Timestamp.toObject(message.chatTime, options);
                    if (message.channelId != null && message.hasOwnProperty("channelId"))
                        object.channelId = message.channelId;
                    return object;
                };
    
                /**
                 * Converts this ChatMessage to JSON.
                 * @function toJSON
                 * @memberof chat.v1.ChatMessage
                 * @instance
                 * @returns {Object.<string,*>} JSON object
                 */
                ChatMessage.prototype.toJSON = function toJSON() {
                    return this.constructor.toObject(this, $protobuf.util.toJSONOptions);
                };
    
                /**
                 * Gets the default type url for ChatMessage
                 * @function getTypeUrl
                 * @memberof chat.v1.ChatMessage
                 * @static
                 * @param {string} [typeUrlPrefix] your custom typeUrlPrefix(default "type.googleapis.com")
                 * @returns {string} The default type url
                 */
                ChatMessage.getTypeUrl = function getTypeUrl(typeUrlPrefix) {
                    if (typeUrlPrefix === undefined) {
                        typeUrlPrefix = "type.googleapis.com";
                    }
                    return typeUrlPrefix + "/chat.v1.ChatMessage";
                };
    
                return ChatMessage;
            })();
    
            return v1;
        })();
    
        return chat;
    })();
    
    $root.google = (function() {
    
        /**
         * Namespace google.
         * @exports google
         * @namespace
         */
        var google = {};
    
        google.protobuf = (function() {
    
            /**
             * Namespace protobuf.
             * @memberof google
             * @namespace
             */
            var protobuf = {};
    
            protobuf.Timestamp = (function() {
    
                /**
                 * Properties of a Timestamp.
                 * @memberof google.protobuf
                 * @interface ITimestamp
                 * @property {number|Long|null} [seconds] Timestamp seconds
                 * @property {number|null} [nanos] Timestamp nanos
                 */
    
                /**
                 * Constructs a new Timestamp.
                 * @memberof google.protobuf
                 * @classdesc Represents a Timestamp.
                 * @implements ITimestamp
                 * @constructor
                 * @param {google.protobuf.ITimestamp=} [properties] Properties to set
                 */
                function Timestamp(properties) {
                    if (properties)
                        for (var keys = Object.keys(properties), i = 0; i < keys.length; ++i)
                            if (properties[keys[i]] != null)
                                this[keys[i]] = properties[keys[i]];
                }
    
                /**
                 * Timestamp seconds.
                 * @member {number|Long} seconds
                 * @memberof google.protobuf.Timestamp
                 * @instance
                 */
                Timestamp.prototype.seconds = $util.Long ? $util.Long.fromBits(0,0,false) : 0;
    
                /**
                 * Timestamp nanos.
                 * @member {number} nanos
                 * @memberof google.protobuf.Timestamp
                 * @instance
                 */
                Timestamp.prototype.nanos = 0;
    
                /**
                 * Creates a new Timestamp instance using the specified properties.
                 * @function create
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {google.protobuf.ITimestamp=} [properties] Properties to set
                 * @returns {google.protobuf.Timestamp} Timestamp instance
                 */
                Timestamp.create = function create(properties) {
                    return new Timestamp(properties);
                };
    
                /**
                 * Encodes the specified Timestamp message. Does not implicitly {@link google.protobuf.Timestamp.verify|verify} messages.
                 * @function encode
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {google.protobuf.ITimestamp} message Timestamp message or plain object to encode
                 * @param {$protobuf.Writer} [writer] Writer to encode to
                 * @returns {$protobuf.Writer} Writer
                 */
                Timestamp.encode = function encode(message, writer) {
                    if (!writer)
                        writer = $Writer.create();
                    if (message.seconds != null && Object.hasOwnProperty.call(message, "seconds"))
                        writer.uint32(/* id 1, wireType 0 =*/8).int64(message.seconds);
                    if (message.nanos != null && Object.hasOwnProperty.call(message, "nanos"))
                        writer.uint32(/* id 2, wireType 0 =*/16).int32(message.nanos);
                    return writer;
                };
    
                /**
                 * Encodes the specified Timestamp message, length delimited. Does not implicitly {@link google.protobuf.Timestamp.verify|verify} messages.
                 * @function encodeDelimited
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {google.protobuf.ITimestamp} message Timestamp message or plain object to encode
                 * @param {$protobuf.Writer} [writer] Writer to encode to
                 * @returns {$protobuf.Writer} Writer
                 */
                Timestamp.encodeDelimited = function encodeDelimited(message, writer) {
                    return this.encode(message, writer).ldelim();
                };
    
                /**
                 * Decodes a Timestamp message from the specified reader or buffer.
                 * @function decode
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {$protobuf.Reader|Uint8Array} reader Reader or buffer to decode from
                 * @param {number} [length] Message length if known beforehand
                 * @returns {google.protobuf.Timestamp} Timestamp
                 * @throws {Error} If the payload is not a reader or valid buffer
                 * @throws {$protobuf.util.ProtocolError} If required fields are missing
                 */
                Timestamp.decode = function decode(reader, length, error) {
                    if (!(reader instanceof $Reader))
                        reader = $Reader.create(reader);
                    var end = length === undefined ? reader.len : reader.pos + length, message = new $root.google.protobuf.Timestamp();
                    while (reader.pos < end) {
                        var tag = reader.uint32();
                        if (tag === error)
                            break;
                        switch (tag >>> 3) {
                        case 1: {
                                message.seconds = reader.int64();
                                break;
                            }
                        case 2: {
                                message.nanos = reader.int32();
                                break;
                            }
                        default:
                            reader.skipType(tag & 7);
                            break;
                        }
                    }
                    return message;
                };
    
                /**
                 * Decodes a Timestamp message from the specified reader or buffer, length delimited.
                 * @function decodeDelimited
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {$protobuf.Reader|Uint8Array} reader Reader or buffer to decode from
                 * @returns {google.protobuf.Timestamp} Timestamp
                 * @throws {Error} If the payload is not a reader or valid buffer
                 * @throws {$protobuf.util.ProtocolError} If required fields are missing
                 */
                Timestamp.decodeDelimited = function decodeDelimited(reader) {
                    if (!(reader instanceof $Reader))
                        reader = new $Reader(reader);
                    return this.decode(reader, reader.uint32());
                };
    
                /**
                 * Verifies a Timestamp message.
                 * @function verify
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {Object.<string,*>} message Plain object to verify
                 * @returns {string|null} `null` if valid, otherwise the reason why it is not
                 */
                Timestamp.verify = function verify(message) {
                    if (typeof message !== "object" || message === null)
                        return "object expected";
                    if (message.seconds != null && message.hasOwnProperty("seconds"))
                        if (!$util.isInteger(message.seconds) && !(message.seconds && $util.isInteger(message.seconds.low) && $util.isInteger(message.seconds.high)))
                            return "seconds: integer|Long expected";
                    if (message.nanos != null && message.hasOwnProperty("nanos"))
                        if (!$util.isInteger(message.nanos))
                            return "nanos: integer expected";
                    return null;
                };
    
                /**
                 * Creates a Timestamp message from a plain object. Also converts values to their respective internal types.
                 * @function fromObject
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {Object.<string,*>} object Plain object
                 * @returns {google.protobuf.Timestamp} Timestamp
                 */
                Timestamp.fromObject = function fromObject(object) {
                    if (object instanceof $root.google.protobuf.Timestamp)
                        return object;
                    var message = new $root.google.protobuf.Timestamp();
                    if (object.seconds != null)
                        if ($util.Long)
                            (message.seconds = $util.Long.fromValue(object.seconds)).unsigned = false;
                        else if (typeof object.seconds === "string")
                            message.seconds = parseInt(object.seconds, 10);
                        else if (typeof object.seconds === "number")
                            message.seconds = object.seconds;
                        else if (typeof object.seconds === "object")
                            message.seconds = new $util.LongBits(object.seconds.low >>> 0, object.seconds.high >>> 0).toNumber();
                    if (object.nanos != null)
                        message.nanos = object.nanos | 0;
                    return message;
                };
    
                /**
                 * Creates a plain object from a Timestamp message. Also converts values to other types if specified.
                 * @function toObject
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {google.protobuf.Timestamp} message Timestamp
                 * @param {$protobuf.IConversionOptions} [options] Conversion options
                 * @returns {Object.<string,*>} Plain object
                 */
                Timestamp.toObject = function toObject(message, options) {
                    if (!options)
                        options = {};
                    var object = {};
                    if (options.defaults) {
                        if ($util.Long) {
                            var long = new $util.Long(0, 0, false);
                            object.seconds = options.longs === String ? long.toString() : options.longs === Number ? long.toNumber() : long;
                        } else
                            object.seconds = options.longs === String ? "0" : 0;
                        object.nanos = 0;
                    }
                    if (message.seconds != null && message.hasOwnProperty("seconds"))
                        if (typeof message.seconds === "number")
                            object.seconds = options.longs === String ? String(message.seconds) : message.seconds;
                        else
                            object.seconds = options.longs === String ? $util.Long.prototype.toString.call(message.seconds) : options.longs === Number ? new $util.LongBits(message.seconds.low >>> 0, message.seconds.high >>> 0).toNumber() : message.seconds;
                    if (message.nanos != null && message.hasOwnProperty("nanos"))
                        object.nanos = message.nanos;
                    return object;
                };
    
                /**
                 * Converts this Timestamp to JSON.
                 * @function toJSON
                 * @memberof google.protobuf.Timestamp
                 * @instance
                 * @returns {Object.<string,*>} JSON object
                 */
                Timestamp.prototype.toJSON = function toJSON() {
                    return this.constructor.toObject(this, $protobuf.util.toJSONOptions);
                };
    
                /**
                 * Gets the default type url for Timestamp
                 * @function getTypeUrl
                 * @memberof google.protobuf.Timestamp
                 * @static
                 * @param {string} [typeUrlPrefix] your custom typeUrlPrefix(default "type.googleapis.com")
                 * @returns {string} The default type url
                 */
                Timestamp.getTypeUrl = function getTypeUrl(typeUrlPrefix) {
                    if (typeUrlPrefix === undefined) {
                        typeUrlPrefix = "type.googleapis.com";
                    }
                    return typeUrlPrefix + "/google.protobuf.Timestamp";
                };
    
                return Timestamp;
            })();
    
            return protobuf;
        })();
    
        return google;
    })();

    return $root;
});
