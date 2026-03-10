 # Gemini API Test App                                                                                                    
                                                                                                                           
  A simple Android app to test Google's Gemini API capabilities for reading PDFs and URLs.                                 
                                                                                                                           
  ## Features                                                                                                              
                                                                                                                           
  - **PDF Analysis**: Pick a PDF from your device and get AI-generated summaries                                           
  - **URL Analysis**: Input a URL and analyze its content                                                                  
  - **Custom Prompts**: Modify the prompt to get different types of analysis                                               
  - **Real-time Response**: View Gemini's response directly in the app                                                     
                                                                                                                           
  ## Screenshots                                                                                                           
                                                                                                                                                                                                                                                     
  ### URL Test                                                                                                             
<img width="305" height="612" alt="image" src="https://github.com/user-attachments/assets/00d7c619-f5a5-4d48-9db6-b37e77c47023" />

### PDF Test  
  <img width="305" height="612" alt="image" src="https://github.com/user-attachments/assets/1ad64aae-b40e-473c-9334-09575cb4a614" />
                                                                                                                                              
  ## Requirements                                                                                                          
                                                                                                                           
  - Android 7.0 (API 24) or higher                                                                                         
  - Gemini API key from [Google AI Studio](https://aistudio.google.com/app/apikey)                                                                                                                                      
                                                                                                                           
  Tech Stack                                                                                                               
                                                                                                                           
  - Kotlin                                                                                                                 
  - Jetpack Compose                                                                                                        
  - Google Generative AI SDK (gemini-2.5-flash)                                                                            
  - Material 3                                                                                                             
                                                                                                                           
  Dependencies                                                                                                             
                                                                                                                           
  implementation("com.google.ai.client.generativeai:generativeai:0.9.0")
